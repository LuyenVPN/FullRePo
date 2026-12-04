# 📌 Phân tích Transaction trong hệ thống E-commerce

## 1. Bối cảnh & Nghiệp vụ

Trong hệ thống E-commerce, khi khách hàng thực hiện thanh toán, hệ thống cần đảm bảo hai thao tác xảy ra đồng thời:

- Cập nhật trạng thái đơn hàng (Order) → "PAID"
- Trừ tiền trong ví (Wallet)

### Quy tắc quan trọng:
Hai thao tác này phải nằm trong **cùng một transaction**.  
Nếu một trong hai thất bại → toàn bộ phải rollback.

---

## 2. Vấn đề hiện tại

Thực tế xảy ra lỗi:

- Order đã chuyển sang trạng thái **"PAID"**
- Nhưng tiền trong Wallet **không bị trừ**

👉 Đây là dấu hiệu của việc **vi phạm tính Atomicity trong ACID**

---

## 3. Phân tích code (Trace từng bước)

### Code hiện tại:

```java
public void processPayment(Long orderId, Long walletId, double totalAmount) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    try {
        Order order = session.get(Order.class, orderId);
        order.setStatus("PAID");
        session.update(order);

        if (true) throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");

        Wallet wallet = session.get(Wallet.class, walletId);
        wallet.setBalance(wallet.getBalance() - totalAmount);
        session.update(wallet);

    } catch (Exception e) {
        System.out.println("Lỗi hệ thống: " + e.getMessage());
    } finally {
        session.close();
    }
}