## 1. So sánh `@RestControllerAdvice` và `@AfterThrowing`

| Tiêu chí | `@RestControllerAdvice` | `@AfterThrowing` |
|---|---|---|
| Phạm vi hoạt động | Tầng Controller / Web | Tầng Service / AOP |
| Mục đích chính | Chuẩn hóa HTTP Response lỗi | Theo dõi và ghi log lỗi |
| Can thiệp JSON trả về | Có | Không |
| Tùy chỉnh HTTP Status | Có | Không |
| Ghi log ngầm | Có thể nhưng không tối ưu | Rất phù hợp |
| Ẩn StackTrace khỏi Client | Có | Không xử lý response |
| Ảnh hưởng business logic | Không | Không |
| Dùng cho audit/debug | Không tối ưu | Phù hợp |
| Gom lỗi tập trung | Có | Không |


## 2. Lựa chọn giải pháp

### Dùng `@RestControllerAdvice`

Để:
- Gom lỗi toàn cục
- Chuẩn hóa JSON response
- Trả HTTP Status phù hợp
- Ẩn StackTrace khỏi Client

Ví dụ response:

```json
{
  "status": 404,
  "message": "Không tìm thấy"
}
```


### Dùng `@AfterThrowing`

Để:
- Ghi log bí mật nội bộ
- Audit lỗi
- Debug hệ thống
- Theo dõi exception ở tầng Service

Client sẽ không nhìn thấy log này.


## 3. Kết luận

Hai công cụ không thay thế nhau mà bổ sung cho nhau:

- `@RestControllerAdvice`
    - xử lý response cho phía client

- `@AfterThrowing`
    - xử lý logging nội bộ hệ thống

Kết hợp cả hai giúp:
- API sạch
- Không lộ StackTrace
- Dễ debug
- Không cần try-catch lồng nhau trong Service