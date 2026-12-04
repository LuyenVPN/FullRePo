# Phân tích cấu hình Logback giữa môi trường Dev và Prod

## Môi trường Dev

- Mục tiêu:
    - Hỗ trợ Developer debug nhanh trong quá trình phát triển.
    - Quan sát log trực tiếp trên terminal/console.

- Đặc điểm:
    - Hiển thị log mức DEBUG để thấy chi tiết luồng chạy.
    - Không cần lưu file lâu dài.
    - Dễ đọc và dễ theo dõi khi code.

- Lợi ích:
    - Debug nhanh.
    - Phát hiện lỗi logic dễ dàng.
    - Không cần mở file log thủ công.


## Môi trường Prod

- Mục tiêu:
    - Theo dõi hệ thống thực tế khi chạy Production.
    - Lưu lịch sử lỗi để điều tra sự cố.

- Đặc điểm:
    - Chỉ ghi log từ mức INFO trở lên để tránh quá nhiều dữ liệu.
    - Ghi log ra file app.log.
    - Tự động rotate log khi vượt 10MB.
    - Giữ log tối đa 30 ngày để tránh đầy ổ cứng.

- Lợi ích:
    - Không mất log khi restart server.
    - Giảm nguy cơ đầy dung lượng ổ cứng.
    - Dễ truy vết lỗi Production.