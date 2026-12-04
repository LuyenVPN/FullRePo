# PHẦN 1 - PHÂN TÍCH LOGIC

## Tại sao tài khoản `user` vẫn truy cập được `/admin/orders`?

Mặc dù ứng dụng đã tích hợp Spring Security nhưng cấu hình hiện tại chỉ kiểm tra người dùng đã đăng nhập hay chưa mà chưa kiểm tra vai trò (Role) của người dùng.

Cấu hình hiện tại:

```java
.authorizeHttpRequests(authorize -> authorize
    .requestMatchers("/").permitAll()
    .anyRequest().authenticated()
)
```

### Phân tích

* `requestMatchers("/")` cho phép tất cả người dùng truy cập trang chủ mà không cần đăng nhập.
* `anyRequest().authenticated()` yêu cầu tất cả các URL còn lại phải được xác thực (đăng nhập thành công).

Khi người dùng đăng nhập bằng tài khoản `user`:

* Request đến `/admin/orders` không khớp với đường dẫn `/`.
* Spring Security tiếp tục áp dụng quy tắc `anyRequest().authenticated()`.
* Vì tài khoản `user` đã đăng nhập thành công nên được phép truy cập.

### Nguyên nhân gốc rễ

Hệ thống chưa cấu hình quy tắc phân quyền cho nhóm đường dẫn `/admin/**`.

Spring Security chỉ xác nhận người dùng đã đăng nhập mà không kiểm tra xem người dùng có vai trò `ADMIN` hay không.

Do đó cả người dùng có vai trò `USER` và `ADMIN` đều có thể truy cập vào `/admin/orders`, gây ra lỗ hổng bảo mật và vi phạm yêu cầu nghiệp vụ.

### Cách khắc phục

Cần bổ sung quy tắc:

```java
.requestMatchers("/admin/**").hasRole("ADMIN")
```

Quy tắc này sẽ yêu cầu người dùng phải có quyền `ROLE_ADMIN` mới được truy cập các chức năng quản trị.

Kết quả:

* USER → Không được truy cập `/admin/orders`.
* ADMIN → Được phép truy cập `/admin/orders`.

Nhờ đó hệ thống đáp ứng đúng yêu cầu phân quyền và tăng cường bảo mật cho ứng dụng.