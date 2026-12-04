# Vận dụng cơ bản - Kiểm tra Web Service của tôi đã “hot” chưa?

## Phần 1 - Phân tích logic

### Nguyên nhân khiến client không nhận được dữ liệu JSON hợp lệ

Trong phương thức:

```java
@GetMapping("/hot-products")
public String getHotProducts() {
    List<Product> products = new ArrayList<>();

    products.add(new Product("HP001", "Áo thun 'Code is Life'", 199.000));
    products.add(new Product("HP002", "Móc khóa 'Bug Free'", 99.000));

    return products.toString();
}
```

Mặc dù danh sách `products` đã được thêm dữ liệu, nhưng phương thức lại trả về:

```java
//products.toString();
```

Điều này gây ra vấn đề nghiêm trọng vì:

- `toString()` chỉ chuyển đối tượng Java thành chuỗi văn bản thông thường.
- Kết quả trả về KHÔNG phải JSON hợp lệ.
- Client frontend/mobile thường mong đợi dữ liệu JSON để parse.

Ví dụ dữ liệu thực tế có thể nhận được:

```text
[Product@4f3f5b24, Product@15aeb7ab]
```

hoặc:

```text
[com.example.Product@123abc]
```

Đây chỉ là chuỗi text mô tả object trong Java, hoàn toàn không có cấu trúc JSON.

---

## Vì sao Spring Boot không tự chuyển thành JSON?

Spring Boot với annotation `@RestController` có khả năng:

- tự động serialize object Java
- chuyển object thành JSON bằng thư viện Jackson

Tuy nhiên điều này chỉ xảy ra khi:

- phương thức trả về object/list trực tiếp

Ví dụ đúng:

```java
public List<Product> getHotProducts();
```

Nhưng trong đoạn code hiện tại:

```java
public String getHotProducts();
```

Spring hiểu rằng:

- bạn muốn trả về text thông thường (`text/plain`)
- chứ không phải object cần convert sang JSON

Do đó client không thể parse dữ liệu.

---