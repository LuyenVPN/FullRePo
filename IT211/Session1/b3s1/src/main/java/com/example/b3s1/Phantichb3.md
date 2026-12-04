# Vận dụng chuyên sâu - Tối ưu và Kiểm soát API Quản lý Kho hàng

# Phần 1 - Phân tích logic

## 1. Vai trò của HTTP Status Codes trong REST API

HTTP Status Code giúp client biết chính xác kết quả xử lý request của server.

Một REST API tốt cần trả về đúng mã trạng thái để:

- frontend/mobile dễ xử lý lỗi
- debug dễ hơn
- hệ thống hoạt động ổn định
- giao tiếp rõ ràng giữa client và server

---

# Một số status code quan trọng

| Status Code | Ý nghĩa |
|---|---|
| 200 OK | Request thành công |
| 201 Created | Tạo dữ liệu thành công |
| 204 No Content | Xóa thành công |
| 404 Not Found | Không tìm thấy dữ liệu |
| 500 Internal Server Error | Lỗi server |

---

# 2. Vì sao không nên trả về null?

Ví dụ sai:

```java
@GetMapping("/{id}")
public Item getItem(@PathVariable Long id) {
    return null;
}
```

Khi đó client:

- không biết item không tồn tại
- không biết server lỗi
- khó xử lý logic giao diện

---

# Ví dụ đúng

```java
return new ResponseEntity<>(
        HttpStatus.NOT_FOUND
);
```

Client sẽ nhận:

```http
404 Not Found
```

Frontend có thể:

- hiển thị thông báo lỗi
- redirect người dùng
- retry hợp lý

---

# 3. Vai trò của ResponseEntity

`ResponseEntity<?>` giúp:

- trả dữ liệu
- trả status code
- kiểm soát response rõ ràng

Ví dụ:

```java
return new ResponseEntity<>(
        item,
        HttpStatus.CREATED
);
```

---

# 4. Content Negotiation là gì?

Content Negotiation cho phép client chọn định dạng dữ liệu:

- JSON
- XML

thông qua header:

```http
Accept: application/json
```

hoặc:

```http
Accept: application/xml
```

---

# 5. Vì sao cần Jackson Dataformat XML?

Spring Boot mặc định chỉ hỗ trợ JSON.

Muốn hỗ trợ XML cần thêm dependency:

```gradle
implementation 'com.fasterxml.jackson.dataformat:jackson-dataformat-xml'
```

Thư viện này giúp:

- chuyển Java object → XML
- hỗ trợ Content Negotiation với XML

---

# Kết luận

Một REST API tốt cần:

- sử dụng đúng HTTP method
- trả đúng status code
- dùng ResponseEntity để kiểm soát response
- hỗ trợ JSON/XML giúp hệ thống linh hoạt hơn