# Phân tích: Vì sao Parameterized Logging tối ưu hơn dùng dấu +

- Khi dùng dấu +:
    - Java sẽ nối chuỗi trước khi logger kiểm tra cấp độ log.
    - Dù log INFO bị tắt thì CPU vẫn phải tạo chuỗi mới.
    - Gây tốn tài nguyên và giảm hiệu năng hệ thống.

- Khi dùng Parameterized {}:
    - Logger chỉ format chuỗi khi level log được bật.
    - Nếu log không cần ghi thì sẽ bỏ qua việc nối chuỗi.
    - Giúp giảm tạo object String không cần thiết và tối ưu CPU.

- Ngoài ra:
    - Code ngắn gọn hơn.
    - Dễ đọc và dễ bảo trì hơn.