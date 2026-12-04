# Bài tập: Hủy Đơn Hàng Gấp

## Phần 1: Phân tích logic

### Nguyên nhân lỗi
- Method dùng `@Query` với câu lệnh `UPDATE` nhưng **thiếu annotation @Modifying**
- Spring Data JPA mặc định hiểu `@Query` là **SELECT**
- Vì vậy:
    - Câu lệnh không được thực thi như một lệnh thay đổi dữ liệu
    - Không có lỗi biên dịch
    - Không update xuống database

### Kết luận
- Thiếu `@Modifying` → UPDATE không chạy
- Ngoài ra cần `@Transactional` để đảm bảo commit dữ liệu

---

## Phần 2: Cách sửa đúng

### Code hoàn chỉnh

```java
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Modifying
    @Transactional
    @Query("UPDATE Order o SET o.status = 'CANCELLED' WHERE o.id = :orderId")
    int cancelFraudulentOrder(@Param("orderId") Long orderId);
}

``` 

### Giải thích
- @Modifying: đánh dấu đây là câu lệnh UPDATE/DELETE
- @Transactional: đảm bảo transaction để commit
- Trả về int: số dòng bị ảnh hưởng (best practice)