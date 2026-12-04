# Bài tập: Tra Cứu Lịch Sử Đơn Hàng

## 1. Bối cảnh & Vấn đề
Hệ thống hiện tại load toàn bộ đơn hàng → gây chậm, đơ UI và khó tìm kiếm.

Yêu cầu:
- Lọc theo trạng thái
- Phân trang
- Sắp xếp
- Chống lỗi khi user sửa URL

---

## 2. Input (Query Parameters)

Controller nhận từ URL:

- userId: mã người dùng
- page: số trang (mặc định = 0)
- size: số phần tử/trang (mặc định = 10)
- status: trạng thái đơn (ALL / PROCESSING / DELIVERED / CANCELLED)
- sortBy: cột sắp xếp (createdAt, totalAmount)
- direction: asc | desc

Ví dụ: /orders?userId=1&page=0&size=10&status=DELIVERED&sortBy=createdAt&direction=desc



---

## 3. Output (Model trả về View)

- orders: danh sách đơn hàng
- currentPage: trang hiện tại
- totalPages: tổng số trang
- status: trạng thái đang lọc
- sortBy: cột sắp xếp
- direction: chiều sắp xếp

---

## 4. Giải pháp kỹ thuật

Sử dụng Spring Data JPA:

- Page<T>: dữ liệu + metadata phân trang
- Pageable: cấu hình page + size
- Sort: cấu hình sắp xếp

---

## 5. Luồng xử lý

1. Browser gửi request (URL có params)
2. Controller nhận params
3. Service:
    - validate page
    - validate sortBy
    - build Pageable
4. Repository truy vấn DB
5. Controller đưa dữ liệu vào Model
6. View hiển thị

---

## 6. Xử lý bẫy dữ liệu

### Bẫy 1: page không hợp lệ

- page < 0 → gán = 0
- page > totalPages → gán = trang cuối

---

### Bẫy 2: sortBy không tồn tại

- Nếu không thuộc danh sách hợp lệ:
  → dùng mặc định: createdAt DESC

---

## 7. Kết luận

Giải pháp:
- Phân trang: Page + Pageable
- Sắp xếp: Sort
- Lọc: query method

Ưu điểm:
- Tăng hiệu năng
- Tránh crash hệ thống
- Trải nghiệm người dùng tốt hơn