# Phân tích cấp độ Log phù hợp

- INFO:
    - Dùng cho các hoạt động chạy thành công bình thường của hệ thống.
    - Ví dụ: Áp dụng mã giảm giá thành công cho người dùng.

- WARN:
    - Dùng cho các lỗi nghiệp vụ do người dùng gây ra nhưng hệ thống vẫn hoạt động bình thường.
    - Ví dụ:
        - Mã giảm giá hết hạn.
        - Người dùng nhập sai mã.
    - Không cần Dev xử lý gấp.

- ERROR:
    - Dùng cho lỗi hệ thống nghiêm trọng hoặc lỗi kỹ thuật.
    - Ví dụ:
        - Mất kết nối database.
        - Exception logic.
        - Lỗi server.
    - Cần Dev kiểm tra và sửa ngay.