# Bài 3: Logic Đơn thuốc & Cascade

## 1. Bối cảnh & vai trò
- Một **Prescription (Đơn thuốc)** có nhiều **PrescriptionDetail (Chi tiết đơn thuốc)**.
- Quan hệ: **One-to-Many**
    - 1 đơn thuốc → nhiều chi tiết thuốc
    - 1 chi tiết → thuộc về 1 đơn thuốc

---

## 2. Vấn đề hiện tại

Lỗi gặp phải: TransientObjectException: object references an unsaved transient instance

### Nguyên nhân

- Khi gọi:
  ```java
  session.save(prescription);

- Hibernate chỉ lưu Prescription
- Nhưng danh sách details chứa các object PrescriptionDetail chưa được lưu
- Vì không có Cascade, Hibernate không tự động lưu các object con

## Kết quả:

- Hibernate phát hiện object con chưa có ID (transient)
  → Ném lỗi TransientObjectException


## 3. Tại sao cần CascadeType.ALL?
    Ý nghĩa Cascade: Cascade cho phép Hibernate tự động lan truyền hành động từ cha → con

| Cascade | Ý nghĩa                 |
| ------- | ----------------------- |
| PERSIST | Lưu cha → tự lưu con    |
| REMOVE  | Xóa cha → xóa con       |
| MERGE   | Update cha → update con |
| ALL     | Bao gồm tất cả          |

## 4. Tại sao nên dùng FetchType.LAZY?
    Nếu dùng EAGER
* Luôn load toàn bộ danh sách chi tiết
*    Gây:
*    Tốn bộ nhớ
*    Giảm hiệu năng
*    Query phức tạp (JOIN lớn)


    Nếu dùng LAZY
* Chỉ load khi cần dùng
* Tối ưu:
* Hiệu năng
* Bộ nhớ

## 5. Luồng dữ liệu khi gọi session.save(prescription)
```java
  [Start]
    ↓
  Create Prescription
    ↓
  Add List<PrescriptionDetail>
    ↓
  session.save(prescription)
    ↓
  Hibernate kiểm tra Cascade
    ↓
  CascadeType.ALL ?
    ↓ YES
  → Lưu Prescription
  → Lưu từng PrescriptionDetail
    ↓
  Commit transaction
    ↓
  [Done]