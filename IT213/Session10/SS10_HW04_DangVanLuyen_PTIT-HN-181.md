# BÀI 4: GIÁM SÁT CHI PHÍ & PHÂN TÍCH LATENCY

## 1. Tổng quan

Khi RikkeiPay sử dụng nhiều LLM như Gemini-2.5-Flash, DeepSeek-V3 hoặc các model custom, hai chỉ số quan trọng cần theo dõi là:

* **Token usage**: số token input/output.
* **Cost**: chi phí của mỗi lần gọi model.
* **Latency**: thời gian xử lý của từng bước.
* **Total request latency**: tổng thời gian xử lý một request.
* **RAG latency**: thời gian truy vấn Vector Database.
* **Generation latency**: thời gian LLM sinh câu trả lời.

Langfuse ghi nhận usage và cost trên các `generation`/`embedding` observations, sau đó có thể tổng hợp theo model, user, session, feature hoặc prompt version.

---

# 2. Token Tracking

## 2.1. Token là gì?

LLM không xử lý trực tiếp toàn bộ câu văn như một chuỗi duy nhất mà chia text thành các đơn vị gọi là token.

Ví dụ:

```text
Input:
"Hãy kiểm tra số dư tài khoản"

Output:
"Số dư của bạn là 5 triệu đồng."
```

Có thể được biểu diễn khái quát:

```text
Input tokens  = 8
Output tokens = 10
Total tokens  = 18
```

Trong Langfuse, usage có thể được biểu diễn bằng các bucket như:

```text
input
output
total
```

Ngoài ra có thể có các loại chuyên biệt như cached input hoặc reasoning tokens.

Điểm quan trọng là các bucket usage phải **không chồng lấn**; nếu đưa cùng một token vào nhiều bucket, usage/cost có thể bị tính trùng. Langfuse cũng lưu ý `total` là tổng các bucket chứ không phải một bucket độc lập để cộng thêm lần nữa.

---

# 3. Langfuse lấy token từ đâu?

Có hai cơ chế chính.

## Cách 1: Ingest usage từ provider/integration

Đây là cách chính xác nhất khi provider trả về usage.

Ví dụ provider trả:

```json
{
  "prompt_tokens": 1000,
  "completion_tokens": 300,
  "total_tokens": 1300
}
```

Langfuse có thể ghi nhận:

```text
input  = 1000
output = 300
total  = 1300
```

Với các integration được hỗ trợ, usage có thể được tự động thu thập.

---

## Cách 2: Langfuse suy ra token

Nếu generation có model/tokenizer phù hợp nhưng không gửi trực tiếp usage, Langfuse có thể dùng tokenizer của model để tính usage.

Ví dụ:

```text
Input text
    ↓
Tokenizer
    ↓
Input token count
```

và:

```text
Output text
    ↓
Tokenizer
    ↓
Output token count
```

Tuy nhiên cách này không phải lúc nào cũng chính xác.

Đặc biệt với một số reasoning model, token nội bộ không xuất hiện trong output text nên Langfuse không thể tự suy ra đầy đủ usage. Trong trường hợp đó cần ingest usage từ provider.

---

# 4. Spring AI và Token Tracking

Trong Spring AI, các AI calls có thể được instrument bằng OpenTelemetry.

Kiến trúc hiện tại được Langfuse hướng dẫn:

```text
Spring AI
    ↓
Micrometer / OpenTelemetry
    ↓
OTLP
    ↓
Langfuse
```

Spring AI tạo các observation/span chứa thông tin model và token usage; OpenTelemetry exporter gửi chúng tới Langfuse OTLP endpoint.

Langfuse hiện có hướng dẫn tích hợp Spring AI chính thức theo cách này.

Ví dụ:

```text
ChatClient
    ↓
ChatModel
    ↓
Spring AI Observation
    ↓
OpenTelemetry Span
    ↓
Langfuse Generation
```

Các span có thể chứa những thuộc tính như model name và GenAI token usage.

---

# 5. Cost Tracking

Token usage chưa phải cost.

Langfuse cần:

```text
Token usage
      +
Model price
      ↓
Cost
```

Ví dụ giả sử:

```text
Input:
10,000 tokens

Output:
2,000 tokens
```

và bảng giá giả định:

```text
Input price  = $0.30 / 1M tokens
Output price = $2.50 / 1M tokens
```

Thì:

```text
Input cost
= 10,000 / 1,000,000 × 0.30
= $0.003

Output cost
= 2,000 / 1,000,000 × 2.50
= $0.005

Total
= $0.008
```

Công thức tổng quát:

```text
Input Cost
    = Input Tokens × Input Price

Output Cost
    = Output Tokens × Output Price

Total Cost
    = Input Cost + Output Cost
```

Langfuse thực hiện việc ánh xạ model → model definition → price → usage để suy ra cost nếu cost chưa được ingest trực tiếp. Nếu usage/cost được gửi trực tiếp từ provider thì giá trị ingest được ưu tiên hơn giá trị inferred.

---

# 6. Model Price List

Langfuse có Model Definitions/Prices.

Ví dụ:

```text
Model
Gemini-2.5-Flash

Input price
$X / 1M tokens

Output price
$Y / 1M tokens
```

Khi generation gửi:

```text
model = gemini-2.5-flash
```

Langfuse tìm model definition phù hợp.

Sau đó:

```text
model name
     ↓
match_pattern
     ↓
price definition
     ↓
token usage
     ↓
calculated cost
```

Model definition được match dựa trên `model` của generation với `match_pattern`, và custom/user-defined models được ưu tiên hơn model definitions do Langfuse duy trì.

---

# 7. Cấu hình Custom Model Price trên Langfuse

Trong Langfuse Dashboard:

```text
Project
   ↓
Project Settings
   ↓
Models
   ↓
Add / "+"
   ↓
Create Model Definition
```

Sau đó cấu hình các thông tin như:

```text
Model Name
Match Pattern
Input Price
Output Price
Tokenizer
```

Ví dụ custom model:

```text
Model:
deepseek-v3-rikkeipay

Match Pattern:
^deepseek-v3-rikkeipay$

Input:
0.20 USD / 1M tokens

Output:
0.80 USD / 1M tokens
```

Sau khi lưu, generation có:

```text
model = deepseek-v3-rikkeipay
```

sẽ được Langfuse match với model definition.

Langfuse cho phép tạo custom model definitions trực tiếp trong Project Settings > Models hoặc thông qua Models API.

---

# 8. Pricing Tier

Một số model có giá khác nhau tùy context size hoặc request configuration.

Ví dụ:

```text
Input <= 200K
    ↓
Standard price

Input > 200K
    ↓
Large-context price
```

Langfuse hiện hỗ trợ pricing tiers với:

* Name.
* Priority.
* Conditions.
* Prices.

Các tier được đánh giá theo priority và tier đầu tiên thỏa điều kiện sẽ được sử dụng; nếu không có tier điều kiện nào match thì dùng default tier.

Điều này đặc biệt quan trọng khi phân tích cost của những request RAG có context rất lớn.

---

# 9. So sánh chi phí Gemini-2.5-Flash và DeepSeek-V3

Không nên hardcode giá vào Java.

Thay vào đó:

```text
                    Langfuse
                       │
             ┌─────────┴─────────┐
             ▼                   ▼
      Gemini-2.5-Flash      DeepSeek-V3
             │                   │
        Price Definition    Price Definition
             │                   │
             ▼                   ▼
       Token Usage          Token Usage
             │                   │
             ▼                   ▼
           Cost                Cost
```

Sau đó Dashboard có thể group:

```text
Model
Total Tokens
Total Cost
Average Cost / Generation
```

và so sánh:

```text
Gemini-2.5-Flash
        VS
DeepSeek-V3
```

---

# 10. Tính chi phí trung bình mỗi AI call

Giả sử trong một khoảng thời gian:

```text
Total AI Calls = 10,000
Total Cost = $50
```

Ta có:

```text
Average Cost / Call

= Total Cost / Total Calls

= 50 / 10,000

= $0.005
```

Trong production nên theo dõi thêm:

```text
Average cost
P50 cost
P95 cost
P99 cost
```

để phát hiện những request bất thường.

Langfuse Metrics API hỗ trợ aggregate cost, token usage, volume và latency theo nhiều dimension/filter, phù hợp để xây dựng báo cáo tự động.

---

# 11. Latency là gì?

Latency là thời gian cần để một operation hoàn thành.

Ví dụ:

```text
User Request
     │
     ├── Retrieval = 150 ms
     │
     ├── Prompt building = 20 ms
     │
     └── LLM Generation = 1,800 ms
                         │
                         ▼
                    Total = 1,970 ms
```

Langfuse lưu latency/duration trên observations và có thể aggregate chúng ở trace level.

---

# 12. Latency trong RAG

Một pipeline RAG điển hình:

```text
User Question
      │
      ▼
Embedding
      │
      ▼
Vector DB Retrieval
      │
      ▼
Top-K Documents
      │
      ▼
Prompt Construction
      │
      ▼
LLM Generation
      │
      ▼
Final Answer
```

Có thể chia latency:

```text
T_total
=
T_embedding
+
T_retrieval
+
T_prompt
+
T_generation
```

---

# 13. Xác định bottleneck Retrieval hay Generation

Đây là phần quan trọng nhất của bài.

Trong Langfuse, mở một trace RAG.

Ví dụ trace:

```text
rag-query
│
├── embedding
│     80 ms
│
├── vector-search
│     900 ms
│
└── generation
      700 ms
```

Tổng:

```text
80 + 900 + 700
= 1,680 ms
```

Bottleneck:

```text
Vector Search
= 900 ms
```

→ Retrieval là bottleneck.

---

## Trường hợp 2

```text
rag-query
│
├── embedding
│     80 ms
│
├── vector-search
│     100 ms
│
└── generation
      2,000 ms
```

Tổng:

```text
2,180 ms
```

Bottleneck:

```text
LLM Generation
= 2,000 ms
```

→ Generation là bottleneck.

---

# 14. Cách đọc biểu đồ Latency

Khi phân tích một trace, thực hiện:

### Bước 1

Xem tổng duration của trace.

```text
Total = 2.5s
```

### Bước 2

Mở từng observation.

Ví dụ:

```text
Embedding      100ms
Retrieval      1,400ms
Generation     900ms
```

### Bước 3

Tính tỷ lệ:

```text
Retrieval
= 1400 / 2500
= 56%

Generation
= 900 / 2500
= 36%
```

→ Retrieval là bottleneck.

### Bước 4

Kiểm tra nhiều traces chứ không chỉ một trace.

Ví dụ:

```text
P50 Retrieval = 120ms
P95 Retrieval = 1,200ms
```

Nếu P95 rất cao thì có thể có vấn đề về:

* Vector DB.
* Network.
* Query.
* Index.
* Filter.
* Database load.

Langfuse hỗ trợ phân tích latency theo các dimension như model, user, session, feature và prompt version.

---

# 15. Cách tối ưu nếu Retrieval là bottleneck

Nếu:

```text
Retrieval = 1.5s
Generation = 0.5s
```

thì không nên tập trung tối ưu LLM trước.

Nên kiểm tra:

```text
Vector DB
    ↓
Index
    ↓
Embedding dimension
    ↓
Top-K
    ↓
Metadata filter
    ↓
Network
```

Ví dụ giảm:

```text
Top-K = 20
```

xuống:

```text
Top-K = 5
```

có thể giảm thời gian retrieval và giảm lượng context truyền vào LLM.

---

# 16. Cách tối ưu nếu Generation là bottleneck

Nếu:

```text
Retrieval = 100ms
Generation = 3s
```

thì cần kiểm tra:

* Model.
* Prompt size.
* Output max tokens.
* Context size.
* Model configuration.
* Streaming.
* Model server/network.

Có thể cân nhắc model nhanh hơn.

Ví dụ:

```text
DeepSeek-V3
      ↓
Generation latency cao

Gemini-2.5-Flash
      ↓
Generation latency thấp hơn
```

Sau đó dùng Langfuse để so sánh:

```text
Model
    ├── Cost
    ├── Latency
    ├── Token
    └── Quality
```

Không nên chỉ chọn model có latency thấp nhất mà bỏ qua quality và cost.

---

# 17. Java - Manual Token Usage

Đối với custom/self-hosted model không được tự động capture token usage, có thể gửi usage thủ công.

Ví dụ provider trả:

```text
inputTokens = 1500
outputTokens = 500
totalTokens = 2000
```

Ta cần gửi:

```text
usageDetails:
    input  = 1500
    output = 500
    total  = 2000
```

Langfuse hỗ trợ ingest usage/cost thủ công khi model/provider không được hỗ trợ tự động hoặc khi muốn ghi nhận chính xác số liệu provider trả về.

---

# 18. Java sử dụng OpenTelemetry cho Spring AI

Với Spring AI hiện tại, cách phù hợp là gửi token usage qua OpenTelemetry attributes.

Ví dụ service:

```java id="6h2q7k"
package com.rikkeipay.service;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;

import org.springframework.stereotype.Service;

@Service
public class LangfuseUsageService {

    private final Tracer tracer;

    public LangfuseUsageService(Tracer tracer) {
        this.tracer = tracer;
    }

    public void recordGenerationUsage(
            String model,
            long inputTokens,
            long outputTokens) {

        long totalTokens =
                inputTokens + outputTokens;

        Span span = tracer
                .spanBuilder("custom-llm-generation")
                .startSpan();

        try {

            span.setAttribute(
                    "gen_ai.operation.name",
                    "chat"
            );

            span.setAttribute(
                    "gen_ai.system",
                    "custom"
            );

            span.setAttribute(
                    "gen_ai.request.model",
                    model
            );

            span.setAttribute(
                    "gen_ai.usage.input_tokens",
                    inputTokens
            );

            span.setAttribute(
                    "gen_ai.usage.output_tokens",
                    outputTokens
            );

            /*
             * Một số pipeline cần total token
             * dưới dạng Langfuse-specific attribute.
             */
            span.setAttribute(
                    "langfuse.observation.usage_details.input",
                    inputTokens
            );

            span.setAttribute(
                    "langfuse.observation.usage_details.output",
                    outputTokens
            );

            span.setAttribute(
                    "langfuse.observation.usage_details.total",
                    totalTokens
            );

        } finally {

            span.end();
        }
    }
}
```

Langfuse hỗ trợ nhận OpenTelemetry và map các GenAI attributes vào data model của Langfuse. Endpoint OTLP của Langfuse là `/api/public/otel`.

---

# 19. Cách sử dụng

Ví dụ custom model trả usage:

```java id="8ukbvr"
usageService.recordGenerationUsage(
        "deepseek-v3",
        1500,
        500
);
```

Langfuse nhận:

```text
Model
deepseek-v3

Input
1500

Output
500

Total
2000
```

Nếu đã có Custom Model Definition:

```text
deepseek-v3
     ↓
Custom Model Price
     ↓
1500 input tokens
500 output tokens
     ↓
Calculated Cost
```

---

# 20. Phiên bản tốt hơn: gắn usage vào chính generation span

Trong production không nên tạo một span rời hoàn toàn nếu đã có generation span của Spring AI.

Nên cập nhật usage vào span/observation tương ứng với chính LLM generation:

```text
RAG Trace
│
├── retrieval
│
└── LLM generation
      │
      ├── model
      ├── input tokens
      ├── output tokens
      └── latency
```

Như vậy cost và latency được gắn đúng vào LLM call.

Spring AI + OpenTelemetry hiện đã có integration chính thức và Spring AI có thể phát các AI observations.

---

# 21. Cấu hình OpenTelemetry cơ bản

Ví dụ:

```yaml id="w0e5j9"
spring:
  application:
    name: rikkeipay-ai

  ai:
    chat:
      observations:
        log-prompt: false
        log-completion: false

management:
  tracing:
    sampling:
      probability: 1.0

otel:
  exporter:
    otlp:
      endpoint: ${LANGFUSE_OTEL_ENDPOINT}
      headers:
        Authorization: ${LANGFUSE_AUTH_HEADER}
        x-langfuse-ingestion-version: "4"
```

Với Langfuse Cloud, endpoint OTLP có dạng:

```text
https://cloud.langfuse.com/api/public/otel
```

và authentication dùng HTTP Basic Auth với:

```text
public_key:secret_key
```

được Base64 encode. Langfuse cũng cung cấp endpoint khác nhau theo region/self-hosted deployment.

---

# 22. Báo cáo cho Ban giám đốc

Có thể xây dựng dashboard:

```text
RikkeiPay AI Cost & Performance
```

với các KPI:

```text
┌─────────────────────────────────────┐
│ Total AI Calls        100,000       │
│ Total Cost            $250          │
│ Avg Cost / Call       $0.0025       │
│ Avg Latency           1.2s          │
└─────────────────────────────────────┘
```

### Model comparison

```text
                    Gemini       DeepSeek

Calls               50,000       50,000

Total Tokens        80M          75M

Total Cost          $XXX         $YYY

Avg Cost/Call       $X           $Y

P95 Latency         XXX ms       XXX ms
```

### RAG latency

```text
Embedding        100 ms
Retrieval        300 ms
Prompt           30 ms
Generation       900 ms
-------------------------
Total            1,330 ms
```

Kết luận:

```text
Generation = 67.7%
```

→ Generation là bottleneck.

---

# 23. Một số lỗi thường gặp khi Cost Tracking

## Lỗi 1: Model name không match

Application gửi:

```text
gemini-2.5-flash-custom
```

nhưng Model Definition chỉ có:

```text
gemini-2.5-flash
```

→ Langfuse không match được model definition.

→ Cost có thể không được inferred.

Cần kiểm tra `match_pattern`.

---

## Lỗi 2: Không có usage

Nếu:

```text
input = null
output = null
```

và model cũng không có tokenizer phù hợp:

```text
Cost = unknown
```

---

## Lỗi 3: Ghi nhận một request hai lần

Ví dụ:

```text
Spring AI
    ↓
OTel → Langfuse

Gateway
    ↓
Langfuse
```

Cùng một LLM call bị ghi hai lần.

Khi aggregate:

```text
Actual Cost = $10

Langfuse:
$20
```

Langfuse cũng cảnh báo duplicate instrumentation là một nguyên nhân phổ biến khiến cost bị tính hai lần.

---

# 24. Kết luận

Cơ chế Cost Tracking của Langfuse có thể hiểu đơn giản:

```text
LLM Call
   │
   ├── Model
   ├── Input Tokens
   └── Output Tokens
          │
          ▼
   Model Definition
          │
          ▼
       Price List
          │
          ▼
       Cost
```

Nếu usage được provider/integration gửi lên, Langfuse ưu tiên usage đó. Nếu chưa có usage/cost trực tiếp, Langfuse có thể suy luận từ model definition/tokenizer khi có đủ thông tin.

Đối với model custom:

```text
Custom Model
     ↓
Custom Model Price
     ↓
Manual Token Usage
     ↓
Langfuse
     ↓
Cost
```

Đối với latency RAG:

```text
Total Latency
      │
      ├── Embedding
      ├── Retrieval
      ├── Prompt Processing
      └── Generation
```

Nếu:

```text
Retrieval >> Generation
```

→ tối ưu Vector DB/RAG.

Nếu:

```text
Generation >> Retrieval
```

→ tối ưu model/prompt/context/model configuration.

Cuối cùng, RikkeiPay nên theo dõi đồng thời:

```text
Cost
+
Token Usage
+
Latency
+
Quality
+
Error Rate
```

thay vì chỉ tối ưu một chỉ số. Langfuse hỗ trợ dashboard và Metrics API để phân tích các chỉ số này theo model, user, session, feature và các dimension khác.

**Công thức cần nhớ khi thi:**

```text
Total Tokens = Input Tokens + Output Tokens

Input Cost = Input Tokens × Input Price

Output Cost = Output Tokens × Output Price

Total Cost = Input Cost + Output Cost

Total RAG Latency
= Embedding
+ Retrieval
+ Prompt
+ Generation
```

**Nguyên tắc quan trọng nhất:**

> Token Usage cho biết **dùng bao nhiêu**, Model Price cho biết **mỗi token giá bao nhiêu**, Cost là **kết quả của hai yếu tố đó**; còn Latency cho biết **hệ thống mất bao lâu**, và phải phân tích từng observation để xác định bottleneck.