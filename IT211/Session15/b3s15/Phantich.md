## Tại sao truy cập `/products` không cần đăng nhập?

Trong ứng dụng Spring Boot hiện tại, dự án chưa tích hợp thư viện Spring Security nên không có bất kỳ cơ chế xác thực hoặc phân quyền nào được áp dụng.

Khi client gửi request đến endpoint `/products`, Spring Boot sẽ chuyển request trực tiếp đến phương thức `getAllProducts()` trong `ProductController` để xử lý.

```java
@GetMapping("/products")
public List<String> getAllProducts() {
    return Arrays.asList(
        "Laptop Thinkpad",
        "Mouse Logitech",
        "Keyboard Akko"
    );
}
```

Do không có Security Filter nào kiểm tra danh tính người dùng trước khi truy cập tài nguyên nên mọi request đều được phép thực hiện.

## Nguyên nhân gốc rễ

Nguyên nhân chính là dự án chưa thêm dependency:

```xml
<artifactId>spring-boot-starter-security</artifactId>
```

Vì vậy:

* Không có màn hình đăng nhập.
* Không có cơ chế xác thực người dùng.
* Không có cơ chế phân quyền.
* Tất cả endpoint đều được truy cập công khai.

Điều này dẫn đến nguy cơ lộ thông tin sản phẩm và vi phạm yêu cầu bảo mật của hệ thống.

## Giải pháp

Tích hợp Spring Security vào dự án và cấu hình:

* Cho phép truy cập công khai tới `/`.
* Yêu cầu đăng nhập đối với tất cả endpoint còn lại.
* Tạo tài khoản kiểm thử:

    * Username: admin
    * Password: password123

Sau khi cấu hình, người dùng phải đăng nhập thành công mới có thể truy cập `/products`.