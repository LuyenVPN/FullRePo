# Bài 3: Flash Sale (Concurrency & Isolation Level)

## 1. Bối cảnh

Hệ thống flash sale iPhone 15 có số lượng giới hạn. Khi nhiều người mua cùng lúc, hệ thống phải kiểm tra tồn kho, nếu đủ
thì tạo đơn và trừ kho, nếu không thì từ chối.

## 2. Vấn đề

Khi nhiều request đồng thời truy cập cùng một sản phẩm, xảy ra race condition dẫn đến:

- Bán vượt số lượng (oversell)
- Dữ liệu không nhất quán
- Có thể xảy ra stock âm nếu không kiểm soát

## 3. Nguyên nhân

- Quy trình Read → Check → Update không an toàn trong môi trường concurrency
- Nhiều thread cùng đọc cùng một giá trị stock tại một thời điểm

## 4. Giải pháp

### 4.1 Pessimistic Lock

Khóa bản ghi khi đọc dữ liệu:

- Thread khác phải chờ
- Không xảy ra oversell

Ưu điểm: an toàn tuyệt đối  
Nhược điểm: giảm hiệu năng khi tải cao

### 4.2 Optimistic Lock

Dùng @Version để kiểm tra xung đột:

- Không khóa dữ liệu
- Nếu conflict sẽ throw exception

Ưu điểm: hiệu năng tốt  
Nhược điểm: có thể retry nhiều lần

## 5. Luồng xử lý

1. Bắt đầu transaction
2. Lock hoặc đọc dữ liệu sản phẩm
3. Kiểm tra stock
4. Nếu đủ → trừ stock và tạo order
5. Commit transaction
6. Trả kết quả

## 6. Kiểm thử

Mô phỏng 10 người mua đồng thời:

- Nếu đúng: chỉ tối đa số lượng tồn kho được mua thành công
- Không được xảy ra stock âm hoặc bán vượt