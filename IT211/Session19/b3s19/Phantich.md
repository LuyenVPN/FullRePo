# PHẦN 1 - PHÂN TÍCH LOGIC

## 1. Đánh giá cơ chế hiện tại

Trong hệ thống hiện tại, mỗi Refresh Token được lưu trong cơ sở dữ liệu và được sử dụng để cấp lại Access Token khi Access Token hết hạn.

Khi người dùng đăng xuất, hệ thống chỉ thực hiện xóa hoặc vô hiệu hóa Refresh Token hiện tại.

Ví dụ:

```java
refreshTokenRepository.deleteByToken(token);
```

Cách làm này chỉ ảnh hưởng đến một Refresh Token cụ thể.



## 2. Hạn chế của cơ chế hiện tại

### Hạn chế 1: Không quản lý theo thiết bị

Hiện tại Refresh Token chưa lưu thông tin thiết bị.

Ví dụ:

Người dùng đăng nhập trên:

* Điện thoại
* Laptop
* Máy tính bảng

Hệ thống tạo 3 Refresh Token khác nhau.

Khi người dùng đăng xuất khỏi điện thoại:

```text
Refresh Token của điện thoại bị xóa
Refresh Token của laptop vẫn tồn tại
Refresh Token của máy tính bảng vẫn tồn tại
```

Điều này tạo ra rủi ro bảo mật.



### Hạn chế 2: Không hỗ trợ đăng xuất tất cả thiết bị

Người dùng không thể thực hiện:

```text
Đăng xuất khỏi tất cả thiết bị
```

trong trường hợp:

* Mất điện thoại
* Nghi ngờ tài khoản bị đánh cắp
* Đăng nhập trên máy công cộng



### Hạn chế 3: Không tự động dọn dẹp token hết hạn

Các Refresh Token hết hạn vẫn tồn tại trong database.

Ví dụ:

```text
Token hết hạn từ 6 tháng trước
```

vẫn được lưu trong bảng RefreshToken.

Hậu quả:

* Tăng dung lượng lưu trữ.
* Giảm hiệu năng truy vấn.
* Tăng rủi ro bảo mật.



## 3. Giải pháp cải tiến

### Bổ sung deviceId

Mỗi Refresh Token sẽ liên kết với một thiết bị.

Ví dụ:

```text
deviceId = a1b2c3
deviceId = d4e5f6
deviceId = g7h8i9
```

Nhờ đó hệ thống biết chính xác token thuộc thiết bị nào.



### Logout theo thiết bị

Khi người dùng đăng xuất:

```text
POST /api/auth/logout
```

Client gửi:

```json
{
  "userId": 1,
  "deviceId": "a1b2c3"
}
```

Hệ thống chỉ xóa token của thiết bị đó.



### Logout tất cả thiết bị

Endpoint mới:

```text
POST /api/auth/logoutAllDevices
```

Hệ thống sẽ xóa toàn bộ Refresh Token thuộc người dùng.



### Tự động dọn dẹp

Định kỳ thực hiện:

```java
refreshTokenRepository.deleteByExpiryDateBefore(now);
```

để loại bỏ token đã hết hạn.



## 4. Tầm quan trọng của deviceId

deviceId giúp:

* Xác định chính xác thiết bị.
* Hỗ trợ logout theo từng phiên.
* Hỗ trợ logout toàn bộ thiết bị.
* Tăng khả năng kiểm soát phiên đăng nhập.
* Nâng cao bảo mật hệ thống.

Đây là kỹ thuật được sử dụng phổ biến trong các hệ thống ngân hàng, ví điện tử và thanh toán trực tuyến.



## 5. Kết luận

Giải pháp mới gồm:

* Bổ sung deviceId vào Refresh Token.
* Hỗ trợ logout theo thiết bị.
* Hỗ trợ logout toàn bộ thiết bị.
* Tự động dọn dẹp token hết hạn.

Các cải tiến này giúp tăng cường bảo mật, tối ưu tài nguyên hệ thống và cải thiện trải nghiệm người dùng trên nhiều thiết bị.