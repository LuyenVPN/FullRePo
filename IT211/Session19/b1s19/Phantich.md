# PHẦN 1 - PHÂN TÍCH LOGIC

## 1. Phân tích đoạn code hiện tại

Trong lớp `TokenService`, thời gian sống của Access Token được cấu hình như sau:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS =
        TimeUnit.SECONDS.toMillis(30);
```

Dòng lệnh trên sử dụng lớp `TimeUnit` để chuyển đổi 30 giây sang mili giây.

Giá trị thực tế:

```text
30 giây = 30.000 mili giây
```

Điều này có nghĩa là mỗi Access Token được tạo ra chỉ có hiệu lực trong vòng 30 giây kể từ thời điểm phát hành.



## 2. Cách Access Token được tạo

Trong phương thức `generateAccessToken()`, thời điểm hết hạn của token được xác định như sau:

```java
Date now = new Date();
Date expiryDate = new Date(
        now.getTime() + ACCESS_TOKEN_EXPIRATION_MS
);
```

Quy trình hoạt động:

1. Lấy thời điểm hiện tại (`now`).
2. Cộng thêm giá trị `ACCESS_TOKEN_EXPIRATION_MS`.
3. Gán kết quả làm thời điểm hết hạn (`expiryDate`).
4. JWT được tạo với thông tin hết hạn này.

Ví dụ:

```text
Thời điểm tạo token : 10:00:00
Thời điểm hết hạn   : 10:00:30
```

Sau 30 giây, token sẽ không còn hợp lệ.



## 3. Tại sao người dùng phải đăng nhập lại?

Mỗi khi người dùng gọi API được bảo vệ, hệ thống sẽ thực hiện kiểm tra token:

```java
public boolean validateToken(String token) {
    try {
        Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token);

        return true;
    } catch (Exception e) {
        return false;
    }
}
```

Nếu token đã hết hạn, thư viện JWT sẽ phát sinh ngoại lệ (`ExpiredJwtException`).

Khi đó:

```java
validateToken(token)
```

sẽ trả về:

```text
false
```

Hệ thống xem người dùng chưa được xác thực và yêu cầu đăng nhập lại.

Do Access Token chỉ tồn tại 30 giây nên người dùng thường xuyên bị đăng xuất khi đang sử dụng ứng dụng.



## 4. So sánh với yêu cầu nghiệp vụ

Theo yêu cầu nghiệp vụ:

```text
Access Token phải có thời hạn 15 phút.
```

Tuy nhiên trong code hiện tại:

```text
Access Token chỉ có thời hạn 30 giây.
```

So sánh:

| Yêu cầu nghiệp vụ | Thực tế trong code |
| -- |  |
| 15 phút           | 30 giây            |

Quy đổi:

```text
15 phút = 900 giây
30 giây = 30 giây
```

Token hiện tại ngắn hơn yêu cầu:

```text
900 / 30 = 30 lần
```



## 5. Nguyên nhân gốc rễ

Nguyên nhân của vấn đề là thời gian hết hạn của Access Token được cấu hình không đúng với yêu cầu nghiệp vụ.

Thay vì:

```java
TimeUnit.MINUTES.toMillis(15)
```

đoạn mã lại sử dụng:

```java
TimeUnit.SECONDS.toMillis(30)
```

khiến Access Token hết hạn chỉ sau 30 giây.

Điều này làm cho người dùng liên tục phải đăng nhập lại trong quá trình sử dụng hệ thống, gây gián đoạn trải nghiệm mua sắm và không đáp ứng yêu cầu "trải nghiệm sử dụng liền mạch" của hệ thống.



## 6. Kết luận

Vấn đề phát sinh do Access Token được cấu hình thời gian sống là 30 giây thay vì 15 phút theo yêu cầu nghiệp vụ.

Kết quả là token nhanh chóng hết hạn, quá trình xác thực thất bại và người dùng phải đăng nhập lại liên tục.

Giải pháp là cấu hình lại thời gian sống của Access Token thành:

```java
TimeUnit.MINUTES.toMillis(15)
```

để bảo đảm đúng yêu cầu hệ thống và cải thiện trải nghiệm người dùng.