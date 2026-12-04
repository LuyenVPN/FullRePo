## 1. Định nghĩa Input / Output

### Input

Các method giao dịch nhận dữ liệu như:

```java
withdraw(double amount, String otp)

transfer(String toUser, double amount, String otp)

getBalance()
```

- `amount`: số tiền giao dịch
- `toUser`: tài khoản nhận
- `otp`: mã xác thực OTP



### Output

- Nếu OTP hợp lệ:

```text
Rút tiền thành công
Chuyển khoản thành công
```

- Nếu OTP sai:

```text
OTP không hợp lệ
```

- Nếu OTP rỗng hoặc null:

```text
OTP không được để trống
```

- Với `getBalance()`:

```text
Số dư hiện tại
```

và không cần OTP.



## 2. Tại sao dùng Custom Annotation tối ưu hơn Pointcut theo tên hàm?

### Cách cũ: Quét theo tên method

Ví dụ:

```java
execution(* *withdraw(..))
execution(* *transfer(..))
```

### Nhược điểm

- Phụ thuộc vào tên method
- Đổi tên method sẽ làm mất bảo mật
- Khó mở rộng khi thêm chức năng mới
- Dễ quên cập nhật pointcut
- Không thể hiện rõ method nào cần OTP

Ví dụ:

```java
cashOut()
sendMoney()
```

sẽ không được Aspect bắt nếu pointcut chỉ quét `withdraw` hoặc `transfer`.



## Giải pháp: Dùng Custom Annotation

Tạo annotation:

```java
@RequiresOTP
```

và gắn trực tiếp lên method cần bảo mật:

```java
@RequiresOTP
public String withdraw(...)
```

### Ưu điểm

- Rõ ràng nghiệp vụ
- Không phụ thuộc tên method
- Đổi tên method vẫn hoạt động
- Dễ mở rộng
- Giảm lặp mã kiểm tra OTP
- Tách biệt logic bảo mật và logic nghiệp vụ theo đúng nguyên lý AOP


## 3. Kết luận

Sử dụng Custom Annotation kết hợp AOP giúp:

- Code sạch hơn
- Dễ bảo trì hơn
- Bảo mật tốt hơn
- Tránh lỗi khi mở rộng hệ thống
- Loại bỏ hoàn toàn việc viết lặp logic `verifyOtp` trong service