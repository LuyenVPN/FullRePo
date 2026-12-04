# Bài 2: Dò Lỗi & Tối Ưu Cấu Hình — Xử Lý Bẫy Ô Nhiễm Standard Output (Stdio Pollution)

## 1. Phân tích nguyên nhân kỹ thuật

Trong MCP sử dụng **Stdio Transport**, `System.in` và `System.out` được sử dụng làm kênh giao tiếp trực tiếp giữa MCP Client và MCP Server.

MCP Server phải đọc các message JSON-RPC từ `stdin` và ghi **chỉ các message JSON-RPC hợp lệ ra `stdout`**. MCP Client sẽ đọc `stdout` và phân tích từng message theo giao thức JSON-RPC.

Vì vậy, `stdout` trong Stdio Transport không phải là nơi phù hợp để ghi log thông thường. Mọi nội dung không thuộc JSON-RPC nhưng xuất hiện trên `stdout` đều có thể bị MCP Client hiểu nhầm là một message JSON-RPC.

Ví dụ, nếu Spring Boot in Banner:

```text
  ____             _       _
 / ___| _ __  _ __(_)_ __ | |_
...
```

hoặc Logback ghi:

```text
2026-08-26 22:00:01 INFO  LogisticsMcpServerApplication : Started...
```

vào `System.out`, MCP Client sẽ nhận được các chuỗi này cùng với dữ liệu JSON-RPC.

Ví dụ message hợp lệ:

```json
{"jsonrpc":"2.0","method":"tools/list","id":1}
```

nhưng nếu `stdout` bị ô nhiễm:

```text
  ____             _
2026-08-26 22:00:01 INFO Started...
{"jsonrpc":"2.0","method":"tools/list","id":1}
```

Client sẽ cố gắng parse phần Banner hoặc log như JSON. Do đó sẽ phát sinh lỗi:

```text
Failed to parse JSON-RPC message from MCP Server.
Unexpected token ...
```

### Tại sao lỗi này làm tê liệt Stdio?

Stdio Transport hoạt động dựa trên nguyên tắc:

```text
MCP Client
    |
    | stdin/stdout
    v
MCP Server
```

Trong đó:

* `stdin`: dữ liệu JSON-RPC đi vào MCP Server.
* `stdout`: dữ liệu JSON-RPC trả về MCP Client.
* `stderr`: dành cho diagnostic/logging và không được sử dụng làm kênh JSON-RPC.

Do đó, `stdout` phải được xem như một **protocol channel**, không phải một console log channel.

Chỉ cần một ký tự hoặc một dòng không hợp lệ xuất hiện trước JSON-RPC message, parser phía MCP Client có thể thất bại. Khi parser mất đồng bộ với protocol stream, Client có thể đóng kết nối và MCP Server không thể tiếp tục giao tiếp bình thường.

---

## 2. Bản vá `LogisticsMcpServerApplication.java`

Cần tắt Banner mặc định của Spring Boot bằng `Banner.Mode.OFF`.

```java
package com.rikkei.mcp;

import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LogisticsMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication app =
                new SpringApplication(LogisticsMcpServerApplication.class);

        // Tắt hoàn toàn Spring Boot ASCII Banner
        app.setBannerMode(Banner.Mode.OFF);

        app.run(args);
    }
}
```

### Giải thích

Thay vì gọi trực tiếp:

```java
SpringApplication.run(LogisticsMcpServerApplication.class, args);
```

ta tạo đối tượng `SpringApplication` trước:

```java
SpringApplication app =
        new SpringApplication(LogisticsMcpServerApplication.class);
```

Sau đó cấu hình:

```java
app.setBannerMode(Banner.Mode.OFF);
```

Lệnh này yêu cầu Spring Boot không in ASCII Banner trong quá trình khởi động.

Cuối cùng:

```java
app.run(args);
```

được sử dụng để khởi động ứng dụng.

Việc tắt Banner là cần thiết vì Banner có thể tạo ra output không phải JSON-RPC trên `stdout`.

---

## 3. Bản vá `src/main/resources/logback-spring.xml`

Tạo file:

```text
src/main/resources/logback-spring.xml
```

với nội dung:

```xml
<?xml version="1.0" encoding="UTF-8"?>

<configuration>

    <!-- ConsoleAppender ghi log vào System.err thay vì System.out -->
    <appender name="STDERR" class="ch.qos.logback.core.ConsoleAppender">

        <target>System.err</target>

        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level [%thread] %logger{36} - %msg%n</pattern>
            <charset>UTF-8</charset>
        </encoder>

    </appender>

    <!-- Root logger nhận toàn bộ log từ INFO trở lên -->
    <root level="INFO">
        <appender-ref ref="STDERR"/>
    </root>

    <!-- Cho phép log DEBUG của package ứng dụng -->
    <logger name="com.rikkei.mcp" level="DEBUG"/>

</configuration>
```

### Giải thích cấu hình

Điểm quan trọng nhất là:

```xml
<target>System.err</target>
```

Thay vì để Logback ghi vào:

```text
System.out
```

cấu hình trên buộc Logback ghi log vào:

```text
System.err
```

Root logger:

```xml
<root level="INFO">
    <appender-ref ref="STDERR"/>
</root>
```

đảm bảo các log từ mức **INFO trở lên** như:

* INFO
* WARN
* ERROR

được chuyển sang `System.err`.

Package ứng dụng:

```xml
<logger name="com.rikkei.mcp" level="DEBUG"/>
```

cho phép developer theo dõi thêm các log DEBUG của chính ứng dụng MCP Server.

Như vậy:

```text
Application logs
       |
       v
    Logback
       |
       v
   System.err
```

trong khi:

```text
MCP JSON-RPC
       |
       v
   System.out
       |
       v
   MCP Client
```

Hai luồng dữ liệu được tách biệt hoàn toàn.

---

## 4. Cơ chế tại sao `System.err` không phá vỡ MCP Stdio

Một process trên hệ điều hành thường có ba standard streams:

```text
stdin   → Input
stdout  → Standard Output
stderr  → Error / Diagnostic Output
```

Trong MCP Stdio Transport:

```text
                MCP Server
               /           \
              /             \
        stdin/stdout       stderr
             |               |
             |               |
       JSON-RPC Channel    Log/Debug
             |               |
             v               v
        MCP Client       Developer/Host
```

`stdout` được dành riêng cho dữ liệu giao thức MCP.

Ví dụ:

```json
{"jsonrpc":"2.0","result":{"tools":[]}}
```

Phải được gửi qua `stdout`.

Trong khi log:

```text
2026-08-26 22:00:01 INFO Started MCP Server
```

được gửi qua `stderr`.

MCP Client đọc JSON-RPC từ `stdout`, nên nội dung trên `stderr` không được đưa vào JSON parser của protocol channel.

Do đó developer vẫn có thể theo dõi:

```text
INFO
DEBUG
WARN
ERROR
```

mà không làm biến dạng JSON-RPC stream.

---

## 5. Kết luận

Nguyên nhân chính của lỗi là **Standard Output bị ô nhiễm bởi các nội dung không phải JSON-RPC**, cụ thể là Spring Boot Banner và Logback logs.

Đối với MCP Stdio, cần tuân thủ nguyên tắc:

> **`stdout` chỉ dành cho MCP JSON-RPC; `stderr` dành cho log và diagnostic output.**

Bản vá gồm hai phần:

1. Tắt Spring Boot Banner:

```java
app.setBannerMode(Banner.Mode.OFF);
```

2. Chuyển Logback sang `System.err`:

```xml
<target>System.err</target>
```

Sau khi áp dụng, kiến trúc output sẽ trở thành:

```text
                 MCP Server
                     |
          +----------+----------+
          |                     |
       stdout                 stderr
          |                     |
       JSON-RPC              Logback
          |                     |
          v                     v
     MCP Client             Developer
```

Nhờ đó, MCP Client nhận được một luồng `stdout` sạch chỉ chứa JSON-RPC hợp lệ, trong khi developer vẫn có đầy đủ log hệ thống thông qua `stderr`. Điều này loại bỏ lỗi `Failed to parse JSON-RPC message from MCP Server` do Stdio Pollution.