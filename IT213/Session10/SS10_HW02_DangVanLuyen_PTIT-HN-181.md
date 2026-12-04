# BÀI 2: DÒ LỖI & TỐI ƯU CODE TÍCH HỢP SDK TRACING LANGFUSE

## 1. Phân tích đoạn code cũ

Đoạn code ban đầu có nhiều vấn đề liên quan đến bảo mật và khả năng quản lý tracing.

---

## 1.1. Lỗi hardcode API Key

Trong `LangfuseConfig`:

```java
return new LangfuseClient(
    "pk-lf-1234567890abcdef",
    "sk-lf-0987654321fedcba",
    "https://cloud.langfuse.com"
);
```

Đây là lỗi bảo mật nghiêm trọng.

API key được viết trực tiếp trong source code. Khi source code được:

* Push lên GitHub/GitLab.
* Chia sẻ cho thành viên khác.
* Đóng gói vào Docker image.
* Upload lên CI/CD.
* Lưu trong artifact.

thì Secret Key có nguy cơ bị lộ.

Đặc biệt, `sk-lf-...` là Secret Key nên không được đưa trực tiếp vào source code.

### Cách khắc phục

Đưa thông tin cấu hình ra ngoài source code:

```yaml
langfuse:
  public-key: ${LANGFUSE_PUBLIC_KEY}
  secret-key: ${LANGFUSE_SECRET_KEY}
  base-url: ${LANGFUSE_BASE_URL:https://cloud.langfuse.com}
```

Sau đó truyền các giá trị này thông qua Environment Variables hoặc Secret Manager.

Spring Boot có thể bind nhóm cấu hình bằng `@ConfigurationProperties`.

---

# 1.2. Rò rỉ thông tin PII trong Trace Input

Code cũ:

```java
.input("User " + user +
       " chuyển tiền cho " +
       toAccount +
       " số tiền " +
       amount)
```

Đoạn này gửi trực tiếp thông tin người dùng và tài khoản nhận tiền lên Langfuse.

Ví dụ:

```text
User Nguyen Van A chuyển tiền cho 0123456789 số tiền 5000000
```

Có thể làm lộ:

* Tên khách hàng.
* Số tài khoản.
* Số tiền giao dịch.
* Thông tin liên quan đến giao dịch tài chính.

Đây là vấn đề đặc biệt nghiêm trọng đối với hệ thống ngân hàng.

Langfuse được sử dụng để observability nên telemetry phải được thiết kế theo nguyên tắc **data minimization**: chỉ gửi dữ liệu thực sự cần thiết cho việc debug/monitoring.

### Cách khắc phục

Không gửi raw PII.

Có thể masking:

```text
Nguyen Van A
      ↓
N*** A

0123456789
      ↓
******6789
```

Hoặc tốt hơn, đối với dữ liệu cần correlation nhưng không cần đọc giá trị thật, có thể hash:

```text
0123456789
      ↓
SHA-256
      ↓
a8f1...9d21
```

Hash giúp có thể nhận diện cùng một tài khoản giữa nhiều trace mà không phải lưu số tài khoản thật.

---

# 1.3. Rò rỉ PII trong Trace Output

Code cũ:

```java
trace.output(
    "Thành công chuyển khoản " +
    amount +
    " từ " +
    user +
    " sang " +
    toAccount
);
```

Output tiếp tục chứa:

* User.
* Account number.
* Transaction amount.

Như vậy, dù input được xử lý thì output vẫn có thể làm lộ thông tin nhạy cảm.

Cần đảm bảo **cả input và output đều được masking trước khi gửi telemetry**.

---

# 1.4. Không có `userId`

Code cũ chỉ tạo:

```java
Trace trace = langfuseClient.trace(...)
```

nhưng không gắn:

```text
userId
```

Điều này khiến việc trả lời các câu hỏi như:

```text
Người dùng nào có nhiều giao dịch lỗi?
```

hoặc:

```text
Trace của user X ở đâu?
```

trở nên khó khăn.

Langfuse hỗ trợ `userId` ở cấp trace để phân nhóm và xây dựng metrics theo người dùng.

---

# 1.5. Không có `sessionId`

Code cũ cũng không có:

```text
sessionId
```

Trong một ứng dụng ngân hàng, một phiên giao dịch hoặc một phiên sử dụng có thể chứa nhiều operation.

Ví dụ:

```text
Session: SESSION-123

    ├── Check balance
    ├── Transfer
    ├── Verify OTP
    └── Transaction completed
```

Nếu không có session ID, việc liên kết các operation trong cùng một phiên sẽ khó khăn.

Langfuse sử dụng `sessionId` để nhóm nhiều traces/observations thuộc cùng một session.

---

# 1.6. Không có correlation ID cho giao dịch

Một giao dịch thực tế nên có một ID riêng để liên kết:

```text
Bank Transaction
        ↓
transactionId
        ↓
Langfuse Trace
        ↓
Application Logs
        ↓
Database
```

Không nên dùng tên người dùng hoặc số tài khoản làm trace ID.

Có thể sử dụng:

```java
UUID.randomUUID().toString()
```

để tạo transaction ID nội bộ.

---

# 1.7. Sử dụng `System.out.println`

Code cũ:

```java
System.out.println("Processing transfer...");
```

Đây không phải cách logging phù hợp cho production.

Nên sử dụng SLF4J:

```java
private static final Logger log =
        LoggerFactory.getLogger(TransferService.class);
```

Sau đó:

```java
log.info("Processing transfer transactionId={}", transactionId);
```

Tuy nhiên cũng không nên log raw PII.

---

# 1.8. Field Injection

Code cũ:

```java
@Autowired
private LangfuseClient langfuseClient;
```

Nên chuyển sang constructor injection:

```java
private final LangfuseClient langfuseClient;

public TransferService(LangfuseClient langfuseClient) {
    this.langfuseClient = langfuseClient;
}
```

Ưu điểm:

* Dependency rõ ràng.
* Dễ unit test.
* Field có thể khai báo `final`.
* Phù hợp với best practice của Spring.

---

# 2. Kiến trúc sau khi refactor

Kiến trúc đề xuất:

```text
application.yml
       │
       ▼
Environment Variables
       │
       ▼
LangfuseProperties
       │
       ▼
LangfuseConfig
       │
       ▼
LangfuseClient
       │
       ▼
TransferService
       │
       ├── Generate transactionId
       ├── Generate/receive sessionId
       ├── Mask user/account
       └── Create Trace
               │
               ├── userId
               ├── sessionId
               ├── masked input
               └── masked output
                       │
                       ▼
                    Langfuse
```

---

# 3. Tạo class `LangfuseProperties`

Tạo:

```text
src/main/java/com/rikkeipay/config/LangfuseProperties.java
```

```java
package com.rikkeipay.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "langfuse")
public class LangfuseProperties {

    private String publicKey;
    private String secretKey;
    private String baseUrl;

    public String getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
}
```

Class này có nhiệm vụ đọc cấu hình:

```yaml
langfuse:
  public-key: ...
  secret-key: ...
  base-url: ...
```

thông qua:

```java
@ConfigurationProperties(prefix = "langfuse")
```

---

# 4. Refactor `LangfuseConfig`

File:

```text
LangfuseConfig.java
```

```java
package com.rikkeipay.config;

import io.langfuse.client.LangfuseClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(LangfuseProperties.class)
public class LangfuseConfig {

    @Bean
    public LangfuseClient langfuseClient(
            LangfuseProperties properties) {

        return LangfuseClient.builder()
                .url(properties.getBaseUrl())
                .credentials(
                        properties.getPublicKey(),
                        properties.getSecretKey()
                )
                .build();
    }
}
```

### Ý nghĩa

Thay vì:

```java
"pk-lf-..."
"sk-lf-..."
```

được viết trực tiếp trong Java, code lấy dữ liệu từ:

```java
LangfuseProperties
```

Sau đó Spring Boot lấy giá trị từ:

```text
Environment Variable
        ↓
application.yml
        ↓
@ConfigurationProperties
        ↓
LangfuseClient
```

Java source code không còn chứa Secret Key.

Java SDK hiện tại của Langfuse sử dụng builder với `.url(...)` và `.credentials(...)` trong ví dụ chính thức.

---

# 5. Tạo class PII Masking

Nên tách logic masking thành một class riêng thay vì viết trực tiếp trong `TransferService`.

File:

```text
PiiMasker.java
```

```java
package com.rikkeipay.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.stereotype.Component;

@Component
public class PiiMasker {

    public String maskAccount(String account) {

        if (account == null || account.length() <= 4) {
            return "****";
        }

        int visibleDigits = 4;
        int maskedLength = account.length() - visibleDigits;

        return "*".repeat(maskedLength)
                + account.substring(maskedLength);
    }

    public String maskUser(String user) {

        if (user == null || user.isBlank()) {
            return "anonymous";
        }

        String trimmed = user.trim();

        if (trimmed.length() <= 2) {
            return "**";
        }

        return trimmed.charAt(0)
                + "***"
                + trimmed.charAt(trimmed.length() - 1);
    }

    public String hash(String value) {

        if (value == null || value.isBlank()) {
            return "unknown";
        }

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash =
                    digest.digest(
                            value.getBytes(StandardCharsets.UTF_8)
                    );

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 algorithm not available", e
            );
        }
    }
}
```

---

# 6. Refactor `TransferService`

File:

```text
TransferService.java
```

```java
package com.rikkeipay.service;

import io.langfuse.client.LangfuseClient;
import io.langfuse.client.model.Trace;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TransferService {

    private static final Logger log =
            LoggerFactory.getLogger(TransferService.class);

    private final LangfuseClient langfuseClient;
    private final PiiMasker piiMasker;

    public TransferService(
            LangfuseClient langfuseClient,
            PiiMasker piiMasker) {

        this.langfuseClient = langfuseClient;
        this.piiMasker = piiMasker;
    }

    public void processTransfer(
            String user,
            String toAccount,
            double amount,
            String sessionId) {

        String transactionId =
                UUID.randomUUID().toString();

        /*
         * Không gửi user và account thật lên Langfuse.
         */
        String maskedUser =
                piiMasker.maskUser(user);

        String maskedAccount =
                piiMasker.maskAccount(toAccount);

        /*
         * userId dùng cho correlation.
         *
         * Không nên sử dụng raw PII làm userId.
         * Có thể hash một internal user identifier.
         */
        String userId =
                piiMasker.hash(user);

        /*
         * Nếu sessionId đến từ client,
         * nên validate trước khi sử dụng.
         */
        if (sessionId == null || sessionId.isBlank()) {
            sessionId =
                    UUID.randomUUID().toString();
        }

        /*
         * Chỉ đưa dữ liệu đã masking vào trace.
         */
        String traceInput =
                String.format(
                        "Transfer transactionId=%s, user=%s, toAccount=%s, amount=%.2f",
                        transactionId,
                        maskedUser,
                        maskedAccount,
                        amount
                );

        Trace trace = langfuseClient.trace(
                new Trace()
                        .name("bank-transfer")
                        .userId(userId)
                        .sessionId(sessionId)
                        .input(traceInput)
        );

        try {

            log.info(
                    "Processing transfer transactionId={}, sessionId={}",
                    transactionId,
                    sessionId
            );

            /*
             * Business logic thực tế của giao dịch
             * được thực hiện tại đây.
             */
            boolean success = executeTransfer(
                    user,
                    toAccount,
                    amount
            );

            String traceOutput;

            if (success) {

                traceOutput =
                        String.format(
                                "Transfer successful, transactionId=%s, amount=%.2f",
                                transactionId,
                                amount
                        );

            } else {

                traceOutput =
                        String.format(
                                "Transfer failed, transactionId=%s",
                                transactionId
                        );
            }

            /*
             * Không đưa user hoặc account thật
             * vào output.
             */
            trace.output(traceOutput);

        } catch (Exception ex) {

            /*
             * Không gửi stack trace hoặc thông tin
             * nhạy cảm của exception lên telemetry.
             */
            trace.output(
                    "Transfer failed, transactionId="
                            + transactionId
            );

            log.error(
                    "Transfer failed transactionId={}",
                    transactionId,
                    ex
            );

            throw ex;
        }
    }

    private boolean executeTransfer(
            String user,
            String toAccount,
            double amount) {

        /*
         * TODO:
         * Thực hiện business logic thực tế:
         * - Validate account
         * - Check balance
         * - Lock transaction
         * - Execute transfer
         * - Commit transaction
         */

        return true;
    }
}
```

---

# 7. Điểm quan trọng về `userId` và `sessionId`

Trace sau khi refactor sẽ có cấu trúc:

```text
Trace
│
├── name
│     bank-transfer
│
├── userId
│     SHA-256(user identifier)
│
├── sessionId
│     session-xxx
│
├── input
│     masked data
│
└── output
      masked data
```

Langfuse sử dụng `userId` và `sessionId` làm trace-level attributes. Những attributes này giúp truy vấn, grouping và xây dựng metrics theo user/session.

---

# 8. `application.yml`

File:

```text
src/main/resources/application.yml
```

```yaml
spring:
  application:
    name: rikkeipay-assistant

langfuse:
  public-key: ${LANGFUSE_PUBLIC_KEY}
  secret-key: ${LANGFUSE_SECRET_KEY}
  base-url: ${LANGFUSE_BASE_URL:https://cloud.langfuse.com}
```

Ở đây:

```yaml
${LANGFUSE_PUBLIC_KEY}
```

có nghĩa là Spring Boot sẽ lấy giá trị từ Environment Variable:

```text
LANGFUSE_PUBLIC_KEY
```

Tương tự:

```yaml
${LANGFUSE_SECRET_KEY}
```

sẽ lấy:

```text
LANGFUSE_SECRET_KEY
```

---

# 9. Không nên viết Secret trực tiếp vào application.yml

Không nên:

```yaml
langfuse:
  public-key: pk-lf-123456
  secret-key: sk-lf-098765
```

Mặc dù đã chuyển Key ra khỏi Java source code nhưng vẫn có nguy cơ commit `application.yml` lên Git.

Thay vào đó:

```yaml
langfuse:
  public-key: ${LANGFUSE_PUBLIC_KEY}
  secret-key: ${LANGFUSE_SECRET_KEY}
```

và cấu hình secret ở môi trường chạy ứng dụng.

Ví dụ Windows PowerShell:

```powershell
$env:LANGFUSE_PUBLIC_KEY="pk-lf-xxxxx"
$env:LANGFUSE_SECRET_KEY="sk-lf-xxxxx"
$env:LANGFUSE_BASE_URL="https://cloud.langfuse.com"
```

Linux/macOS:

```bash
export LANGFUSE_PUBLIC_KEY="pk-lf-xxxxx"
export LANGFUSE_SECRET_KEY="sk-lf-xxxxx"
export LANGFUSE_BASE_URL="https://cloud.langfuse.com"
```

---

# 10. Kết quả trước và sau refactor

## Code cũ

```text
Java source
    │
    ├── API Key hardcode ❌
    ├── User thật ❌
    ├── Account thật ❌
    ├── Transaction data ❌
    ├── Không userId ❌
    └── Không sessionId ❌
```

## Code mới

```text
Environment Variables
          │
          ▼
 application.yml
          │
          ▼
@ConfigurationProperties
          │
          ▼
 LangfuseClient
          │
          ▼
 TransferService
          │
          ├── transactionId
          ├── hashed userId
          ├── sessionId
          ├── masked account
          └── masked output
                    │
                    ▼
                 Langfuse
```

---

# 11. Bảng tổng hợp lỗi

| Lỗi                                  | Mức độ           | Giải pháp                                   |
| ------------------------------------ | ---------------- | ------------------------------------------- |
| Hardcode Public Key                  | Trung bình       | Đưa vào configuration                       |
| Hardcode Secret Key                  | **Nghiêm trọng** | Environment Variable/Secret Manager         |
| Gửi tên user thật                    | **Nghiêm trọng** | Mask/Hash                                   |
| Gửi số tài khoản thật                | **Nghiêm trọng** | Mask/Hash                                   |
| Gửi transaction data không kiểm soát | **Nghiêm trọng** | Data minimization                           |
| Không có `userId`                    | Cao              | Thêm userId đã hash/định danh nội bộ        |
| Không có `sessionId`                 | Cao              | Thêm sessionId                              |
| Không có transactionId               | Trung bình       | Generate UUID                               |
| `System.out.println`                 | Trung bình       | SLF4J                                       |
| Field Injection                      | Thấp             | Constructor Injection                       |
| Không xử lý exception telemetry      | Trung bình       | Trace trạng thái failed nhưng không gửi PII |

---

# 12. Kết luận

Đoạn code cũ có hai nhóm vấn đề chính.

### Nhóm 1 – Security

API Secret bị hardcode trong source code và thông tin khách hàng được gửi trực tiếp lên Langfuse.

Đây là rủi ro nghiêm trọng vì telemetry có thể trở thành một nguồn lưu trữ PII ngoài hệ thống nghiệp vụ.

Giải pháp là:

```text
Secret
→ Environment Variable / Secret Manager

PII
→ Mask / Hash

Telemetry
→ Data Minimization
```

### Nhóm 2 – Observability

Trace chưa có:

```text
userId
sessionId
transactionId
```

nên việc truy vết giao dịch chưa hiệu quả.

Sau refactor:

```text
userId
   +
sessionId
   +
transactionId
   +
masked telemetry
```

cho phép đội ngũ LLMOps theo dõi giao dịch mà không cần đưa dữ liệu nhạy cảm của khách hàng vào trace.

**Giải pháp cuối cùng:** Secret được quản lý ngoài source code, PII được masking/hashing trước khi gửi telemetry, và mỗi trace được gắn `userId`, `sessionId` cùng `transactionId` để phục vụ correlation và debugging.

Lưu ý thực tế: Langfuse hiện khuyến nghị tracing dựa trên OpenTelemetry cho các tích hợp mới; Java client hiện tại chủ yếu là API client, trong khi tracing nên dùng OTEL. Vì vậy, nếu triển khai RikkeiPay production theo stack hiện tại, có thể chuyển phần tạo trace sang OpenTelemetry và đặt `user.id`/`langfuse.user.id`, `session.id`/`langfuse.session.id` trên span.