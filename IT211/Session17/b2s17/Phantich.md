# VẬN DỤNG CƠ BẢN - BẢO MẬT API: QUẢN LÝ HÀNG TỒN KHO

## 1. Mô tả bài toán

Trong hệ thống quản lý hàng tồn kho của chuỗi cửa hàng bán lẻ, các API như:

* Thêm sản phẩm
* Cập nhật số lượng sản phẩm
* Xóa sản phẩm
* Xem danh sách tồn kho

đều yêu cầu người dùng phải đăng nhập và gửi JWT hợp lệ.

Để thực hiện điều này, hệ thống sử dụng Spring Security kết hợp với JwtAuthenticationFilter nhằm đọc JWT từ Header Authorization, xác thực token và thiết lập thông tin người dùng vào SecurityContextHolder.

Sau khi triển khai, mặc dù client gửi JWT hợp lệ nhưng các API vẫn trả về lỗi:

```text
403 Forbidden
```

hoặc Spring Security không nhận diện được người dùng đã xác thực.



## 2. Phân tích nguyên nhân lỗi

Trong lớp JwtAuthenticationFilter có đoạn mã:

```java
String jwt = getJwtFromRequest(request);

if (StringUtils.hasText(jwt)
        && tokenProvider.validateToken(jwt, null)) {

    String username =
            tokenProvider.getUsernameFromJWT(jwt);

    UserDetails userDetails =
            userDetailsService.loadUserByUsername(username);
}
```

Có thể thấy phương thức:

```java
tokenProvider.validateToken(jwt, null)
```

được gọi với tham số thứ hai là null.

Theo cách triển khai JwtTokenProvider phổ biến trong Spring Security:

```java
public boolean validateToken(
        String token,
        UserDetails userDetails) {

    String username = extractUsername(token);

    return username.equals(
            userDetails.getUsername())
            && !isTokenExpired(token);
}
```

Phương thức validateToken cần đối tượng UserDetails để:

* Lấy username từ UserDetails.
* So sánh với username lưu trong JWT.
* Kiểm tra token còn hạn sử dụng hay không.

Tuy nhiên JwtAuthenticationFilter lại truyền:

```java
null
```

thay cho UserDetails.

Điều này dẫn tới hai khả năng:

### Trường hợp 1

Phương thức gọi:

```java
userDetails.getUsername()
```

sẽ gây ra:

```text
NullPointerException
```

vì userDetails bằng null.

### Trường hợp 2

validateToken trả về false.

Khi đó điều kiện if không được thỏa mãn:

```java
if (...) {
    ...
}
```

và toàn bộ quá trình thiết lập Authentication bị bỏ qua.



## 3. Hậu quả

Do validateToken không thành công nên:

* UserDetails không được xử lý đúng cách.
* Authentication không được tạo.
* SecurityContextHolder không chứa thông tin người dùng.

Spring Security sẽ xem request là chưa xác thực.

Kết quả:

```text
403 Forbidden
```

hoặc

```text
401 Unauthorized
```

được trả về cho client.



## 4. Điểm không nhất quán giữa JwtAuthenticationFilter và JwtTokenProvider

JwtTokenProvider được thiết kế để xác thực token dựa trên:

```java
validateToken(
    String token,
    UserDetails userDetails
)
```

Trong khi đó JwtAuthenticationFilter lại gọi:

```java
validateToken(jwt, null)
```

Điều này tạo ra sự không nhất quán giữa nơi gọi và nơi xử lý.

JwtAuthenticationFilter chưa tải UserDetails nhưng lại yêu cầu JwtTokenProvider kiểm tra UserDetails.

Do đó trình tự xử lý hiện tại là sai.



## 5. Giải pháp

Trình tự xử lý đúng cần là:

### Bước 1

Lấy JWT từ Header Authorization.

### Bước 2

Trích xuất username từ JWT.

### Bước 3

Tải UserDetails từ UserDetailsService.

### Bước 4

Gọi:

```java
validateToken(jwt, userDetails)
```

để xác thực token.

### Bước 5

Nếu token hợp lệ:

* Tạo UsernamePasswordAuthenticationToken.
* Đưa Authentication vào SecurityContextHolder.

### Bước 6

Cho phép request tiếp tục đi qua Filter Chain.



## 6. Kết luận

Nguyên nhân gây lỗi là JwtAuthenticationFilter truyền giá trị null vào phương thức validateToken mặc dù JwtTokenProvider yêu cầu đối tượng UserDetails để kiểm tra username và thời hạn token.

Giải pháp là tải UserDetails trước, sau đó truyền đối tượng này vào validateToken. Khi token hợp lệ, cần tạo Authentication và lưu vào SecurityContextHolder để Spring Security nhận diện người dùng đã đăng nhập.