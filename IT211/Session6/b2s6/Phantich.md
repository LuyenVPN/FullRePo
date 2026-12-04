# Phân tích vấn đề

## Tại sao chỉ in log trong @Before Advice không thể chặn phương thức gốc?

`@Before Advice` chỉ được thực thi trước phương thức mục tiêu.

Nếu bên trong Advice chỉ dùng:

```java
System.out.println("TRUY CẬP BỊ TỪ CHỐI");
```
thì chương trình chỉ đơn giản là:

In ra thông báo
Tiếp tục chạy phương thức gốc

Vì không có cơ chế nào làm gián đoạn luồng thực thi.