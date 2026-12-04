# PHẦN 1 - PHÂN TÍCH LOGIC

## 1. Phân tích lớp InsecureTokenService

Lớp `InsecureTokenService` sử dụng JWT để tạo và xác thực Access Token. Tuy nhiên, trong quá trình triển khai tồn tại hai lỗ hổng bảo mật nghiêm trọng:

```java
private static final String HARDCODED_SECRET_KEY =
        "ThisIsAVerySecretKeyButItsHardcodedAndTooShort";
```

và

```java
private static final long ACCESS_TOKEN_EXPIRATION_DAYS = 30;
```

Hai lỗi này làm suy giảm đáng kể mức độ bảo mật của hệ thống.


# 2. Lỗ hổng HARDCODED_SECRET_KEY

## Mô tả

Secret Key được ghi trực tiếp trong mã nguồn.

```java
private static final String HARDCODED_SECRET_KEY =
        "ThisIsAVerySecretKeyButItsHardcodedAndTooShort";
```

Khóa này được sử dụng để ký và xác thực JWT.

```java
.signWith(getSigningKey(), SignatureAlgorithm.HS256)
```

Nếu khóa bị lộ, mọi cơ chế bảo mật của JWT sẽ mất tác dụng.


## Nguy cơ

Kẻ tấn công có thể lấy được Secret Key bằng nhiều cách:

* Truy cập trái phép vào source code.
* Reverse Engineering ứng dụng.
* Rò rỉ mã nguồn trên GitHub.
* Nhân viên nội bộ tiết lộ thông tin.
* Log hoặc file backup bị lộ.


## Hậu quả

Sau khi có Secret Key, kẻ tấn công có thể tự tạo JWT hợp lệ.

Ví dụ:

```java
String forgedToken = Jwts.builder()
        .setSubject("admin")
        .signWith(realSecretKeyForAttacker, SignatureAlgorithm.HS256)
        .compact();
```

Token này sẽ được hệ thống chấp nhận vì chữ ký hoàn toàn hợp lệ.


## Kịch bản tấn công

Bước 1:

Kẻ tấn công lấy được Secret Key.

Bước 2:

Tạo JWT mới với:

```text
subject = admin
```

Bước 3:

Ký token bằng Secret Key bị lộ.

Bước 4:

Gửi token tới hệ thống.

Bước 5:

Hệ thống xác thực thành công và cấp quyền quản trị.


# 3. Lỗ hổng ACCESS_TOKEN_EXPIRATION_DAYS

## Mô tả

Access Token được cấu hình tồn tại tới 30 ngày.

```java
private static final long ACCESS_TOKEN_EXPIRATION_DAYS = 30;
```

Token được tạo bằng:

```java
Instant expiry =
        now.plus(ACCESS_TOKEN_EXPIRATION_DAYS,
                 ChronoUnit.DAYS);
```


## Nguy cơ

Nếu token bị đánh cắp thông qua:

* XSS.
* Malware.
* Thiết bị bị mất.
* Proxy độc hại.
* Mạng không an toàn.

thì kẻ tấn công có thể sử dụng token đó liên tục trong vòng 30 ngày.


## Hậu quả

Trong suốt 30 ngày, kẻ tấn công có thể:

* Xem dữ liệu người dùng.
* Thực hiện giao dịch chứng khoán.
* Thay đổi thông tin tài khoản.
* Chiếm quyền sử dụng hệ thống.

Mức độ thiệt hại đặc biệt nghiêm trọng đối với hệ thống tài chính và chứng khoán.


# 4. Tại sao Access Token nên ngắn hạn?

Access Token là thông tin xác thực trực tiếp.

Khi bị lộ:

```text
Token còn hiệu lực
=
Kẻ tấn công được truy cập hệ thống
```

Do đó thời gian sống của Access Token nên ngắn.

Ví dụ:

```text
15 phút
```

Khi token bị đánh cắp, phạm vi khai thác chỉ kéo dài tối đa 15 phút thay vì 30 ngày.


# 5. Giải pháp khắc phục

## Giải pháp 1: Không hardcode Secret Key

Thay vì:

```java
private static final String HARDCODED_SECRET_KEY = "...";
```

sử dụng:

```java
System.getenv("JWT_SECRET_KEY");
```

Secret Key được quản lý bên ngoài ứng dụng.

Ưu điểm:

* Không xuất hiện trong source code.
* Dễ thay đổi khi cần.
* Phù hợp với môi trường production.


## Giải pháp 2: Rút ngắn thời gian sống của Access Token

Thay vì:

```java
ACCESS_TOKEN_EXPIRATION_DAYS = 30;
```

sử dụng:

```java
ACCESS_TOKEN_EXPIRATION_MINUTES = 15;
```

Điều này làm giảm đáng kể thời gian khai thác nếu token bị đánh cắp.


## Giải pháp 3: Ghi log khi xác thực thất bại

Khi phát hiện token không hợp lệ:

```java
catch (Exception e)
```

hệ thống cần ghi log để:

* Theo dõi hành vi bất thường.
* Phát hiện tấn công giả mạo token.
* Hỗ trợ điều tra sự cố bảo mật.


# 6. Kết luận

Hệ thống tồn tại hai lỗ hổng nghiêm trọng:

1. Hardcode Secret Key trong mã nguồn.
2. Access Token có thời gian sống quá dài (30 ngày).

Nếu Secret Key bị lộ, kẻ tấn công có thể tạo JWT giả mạo với bất kỳ quyền hạn nào. Đồng thời Access Token tồn tại 30 ngày giúp kéo dài thời gian khai thác và làm tăng thiệt hại.

Giải pháp đúng là:

* Lưu Secret Key trong biến môi trường `JWT_SECRET_KEY`.
* Giảm thời gian sống Access Token xuống 15 phút.
* Ghi log khi phát hiện token không hợp lệ hoặc giả mạo.

Các biện pháp trên giúp tăng cường đáng kể tính bảo mật cho hệ thống sử dụng JWT.