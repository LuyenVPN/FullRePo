# [Vận dụng cơ bản 2] Gửi Đơn Hàng Mới: POST hay PUT?

---

# 1. Bối cảnh & Nghiệp vụ

Sau khi hoàn thiện API lấy danh sách phim, hệ thống cần xây dựng API nhận đơn đặt hàng từ khách hàng.

Khách hàng sẽ:

1. Nhập thông tin đặt hàng trên app mobile
2. Nhấn nút "Đặt hàng"
3. Hệ thống tạo đơn hàng mới

---

# 2. Yêu cầu nghiệp vụ

Mỗi đơn hàng (`Order`) gồm:

| Thuộc tính | Kiểu dữ liệu |
|---|---|
| customerName | String |
| address | String |
| productId | String |
| quantity | int |

Yêu cầu hệ thống:

- API phải tạo mới đơn hàng
- `orderId` được hệ thống tự sinh
- Dữ liệu gửi từ request body
- Response trả về Order hoàn chỉnh gồm cả `orderId`

---

# 3. Tình huống tranh luận

Đồng nghiệp A nói:

```text
Dùng PUT /api/v1/orders vì chúng ta đang đưa dữ liệu lên server.
```

Đồng nghiệp B nói:

```text
Phải dùng POST /api/v1/orders vì chúng ta đang tạo tài nguyên mới.
```

---

# PHẦN 1 – LÝ THUYẾT

# 1. So sánh POST và PUT

| Tiêu chí | POST | PUT |
|---|---|---|
| Mục đích | Tạo tài nguyên mới | Cập nhật/thay thế tài nguyên |
| Idempotent | Không | Có |
| Server sinh ID | Phù hợp | Không phù hợp |
| Client biết trước ID | Không cần | Thường cần |
| Gọi nhiều lần | Tạo nhiều dữ liệu mới | Kết quả vẫn như cũ |
| Khi nào dùng | Create resource | Update/Replace resource |

---

# 2. Idempotent là gì?

Một request được gọi là **idempotent** khi:

```text
Gửi nhiều lần nhưng kết quả trên server vẫn giống nhau.
```

Ví dụ:

## PUT

```http
PUT /api/v1/orders/1001
```

Gửi 10 lần:

- Vẫn chỉ có order `1001`
- Dữ liệu cuối cùng giống nhau

=> PUT là idempotent.

---

## POST

```http
POST /api/v1/orders
```

Gửi 10 lần:

- Có thể tạo ra 10 đơn hàng khác nhau
- Mỗi đơn hàng có ID mới

=> POST không idempotent.

---

# 3. Đồng nghiệp nào đúng?

Đồng nghiệp **B đúng**.

Vì:

- Chúng ta đang tạo tài nguyên mới (`Order`)
- `orderId` do server tự sinh
- Client chưa biết ID trước khi tạo
- Đây là đúng semantics của HTTP POST

Do đó endpoint đúng là:

```http
POST /api/v1/orders
```

---

# 4. Vì sao không dùng PUT?

PUT thường dùng khi:

- Client biết trước ID
- Muốn cập nhật/thay thế tài nguyên

Ví dụ:

```http
PUT /api/v1/orders/1001
```

Trong bài này:

- Client chưa có `orderId`
- Server tự sinh UUID

=> Không phù hợp với PUT.

---