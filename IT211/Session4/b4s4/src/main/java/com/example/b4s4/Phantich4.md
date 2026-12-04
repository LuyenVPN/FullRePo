# [Vận dụng chuyên sâu] Cập nhật & Xóa Sản Phẩm — PUT và DELETE Đúng Cách

---

# 1. Bối cảnh & Nghiệp vụ

Hệ thống quản lý kho hàng cần hoàn thiện bộ CRUD API cho sản phẩm.

Hiện tại hệ thống đã có:

- GET → lấy danh sách sản phẩm
- POST → tạo sản phẩm mới

Cần bổ sung:

- PUT → cập nhật sản phẩm
- DELETE → xóa sản phẩm

---

# 2. Quy tắc nghiệp vụ

## PUT

```http
PUT /api/v1/products/{productId}
```

- Cập nhật toàn bộ thông tin sản phẩm theo ID

---

## DELETE

```http
DELETE /api/v1/products/{productId}
```

- Xóa sản phẩm theo ID

---

## Ràng buộc

- Nếu `productId` không tồn tại:
    - PUT → trả lỗi phù hợp
    - DELETE → trả lỗi phù hợp

- Sau khi DELETE thành công:
    - Trả thông báo xác nhận
    - Không trả body rỗng

---

# 3. Tình huống bẫy logic

Junior dev viết:

```java
@PostMapping("/products/{productId}")
public Product updateProduct(
        @PathVariable String productId,
        @RequestBody Product p) {

    ...
}
```

---

# PHẦN 1 – PHÂN TÍCH LỖI

# 1. Lỗi thứ nhất — Sai HTTP Method

Junior dev dùng:

```java
@PostMapping
```

để cập nhật dữ liệu.

Đây là sai semantics RESTful API.

---

## Vì sao sai?

`POST` thường dùng để:

- Tạo tài nguyên mới

Trong khi bài toán yêu cầu:

```text
Cập nhật sản phẩm đã tồn tại
```

Do đó phải dùng:

```java
@PutMapping
```

---

# 2. Lỗi thứ hai — Sai ý nghĩa endpoint RESTful

Endpoint:

```http
POST /products/{productId}
```

gây mâu thuẫn logic.

Vì:

- `POST` thường dùng create
- Nhưng URL lại chứa ID tài nguyên đã tồn tại

RESTful chuẩn:

| Chức năng | Method | Endpoint |
|---|---|---|
| Create | POST | /products |
| Update | PUT | /products/{id} |

---

# 3. Lỗi thứ ba — Không xử lý ID không tồn tại

Code của Junior dev không kiểm tra:

```text
productId có tồn tại hay không
```

Điều này có thể gây:

- Update sai dữ liệu
- Trả response không chính xác

---

# 4. Lỗi thứ tư — PUT phải mang tính idempotent

PUT phải có đặc điểm:

```text
Gọi nhiều lần → kết quả cuối cùng giống nhau
```

Dùng POST cho update sẽ làm sai semantics HTTP method.

---

# Kết luận phần phân tích

Junior dev sai ở:

| Lỗi | Giải thích |
|---|---|
| Dùng POST thay vì PUT | Sai REST semantics |
| Endpoint create/update bị lẫn | Không chuẩn RESTful |
| Không kiểm tra ID tồn tại | Dễ lỗi logic |
| Mất tính idempotent của PUT | Sai nguyên tắc HTTP |

---