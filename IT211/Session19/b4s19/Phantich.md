# PHÂN TÍCH RỦI RO VÀ CHIẾN LƯỢC BẢO VỆ REFRESH TOKEN

## 1. Giới thiệu

Trong các hệ thống xác thực hiện đại sử dụng JWT, Access Token thường có thời gian sống ngắn nhằm giảm thiểu rủi ro khi bị đánh cắp. Tuy nhiên để đảm bảo trải nghiệm người dùng không bị gián đoạn, hệ thống sử dụng Refresh Token để cấp mới Access Token mà không yêu cầu người dùng đăng nhập lại.

Mặc dù mang lại sự tiện lợi, Refresh Token lại có thời gian tồn tại dài hơn nhiều so với Access Token. Chính vì vậy Refresh Token trở thành mục tiêu tấn công hấp dẫn đối với tin tặc. Nếu Refresh Token bị lộ, kẻ tấn công có thể liên tục tạo Access Token mới và duy trì quyền truy cập trái phép vào hệ thống trong thời gian dài.

Do đó việc bảo vệ Refresh Token là yêu cầu bắt buộc đối với các hệ thống tài chính, ngân hàng, thương mại điện tử và các ứng dụng chứa dữ liệu nhạy cảm.



# 2. Các kịch bản tấn công Refresh Token

## 2.1 Tấn công Cross-Site Scripting (XSS)

### Mô tả

XSS xảy ra khi ứng dụng web cho phép chèn mã JavaScript độc hại vào trình duyệt của người dùng.

Nếu Refresh Token được lưu trong:

```text
LocalStorage
SessionStorage
```

kẻ tấn công có thể đọc trực tiếp token bằng JavaScript.

Ví dụ:

```javascript
const token = localStorage.getItem("refreshToken");
```

Sau khi lấy được Refresh Token, hacker gửi token về máy chủ của mình và sử dụng token đó để yêu cầu Access Token mới.

### Hậu quả

* Chiếm quyền tài khoản người dùng.
* Duy trì truy cập trong thời gian dài.
* Thực hiện giao dịch trái phép.
* Đánh cắp dữ liệu cá nhân.



## 2.2 Tấn công Man-in-the-Middle (MITM)

### Mô tả

MITM xảy ra khi kẻ tấn công đứng giữa client và server để nghe lén hoặc chỉnh sửa dữ liệu truyền qua mạng.

Nếu ứng dụng sử dụng:

```text
HTTP
```

thay vì:

```text
HTTPS
```

Refresh Token có thể bị đánh cắp trong quá trình truyền tải.

### Hậu quả

* Hacker lấy được Refresh Token hợp lệ.
* Có thể tạo Access Token mới bất cứ lúc nào.
* Duy trì quyền truy cập cho đến khi token bị thu hồi.



## 2.3 Lưu trữ Refresh Token không an toàn

### Mô tả

Một số ứng dụng lưu Refresh Token tại:

```text
LocalStorage
SessionStorage
File hệ thống
Bộ nhớ không mã hóa
```

Khi thiết bị:

* Nhiễm mã độc.
* Bị đánh cắp.
* Bị truy cập trái phép.

Refresh Token có thể bị lấy cắp dễ dàng.

### Hậu quả

* Đánh cắp tài khoản.
* Truy cập trái phép vào dữ liệu nhạy cảm.
* Thực hiện các hành động dưới danh nghĩa người dùng.



## 2.4 Malware và Keylogger

### Mô tả

Phần mềm độc hại trên thiết bị người dùng có thể:

* Đọc LocalStorage.
* Đọc Cookies không bảo vệ.
* Chụp dữ liệu bộ nhớ.

### Hậu quả

Kẻ tấn công lấy được Refresh Token và duy trì quyền truy cập lâu dài.



# 3. Hậu quả khi Refresh Token bị lộ

Refresh Token có tuổi thọ dài hơn Access Token nên hậu quả nghiêm trọng hơn nhiều.

## 3.1 Duy trì quyền truy cập dài hạn

Kẻ tấn công có thể:

```text
Refresh Token
↓
Tạo Access Token mới
↓
Tiếp tục truy cập hệ thống
```

ngay cả khi Access Token cũ đã hết hạn.



## 3.2 Chiếm đoạt tài khoản

Kẻ tấn công có thể:

* Thay đổi thông tin cá nhân.
* Đổi mật khẩu.
* Thay đổi email.
* Thực hiện giao dịch trái phép.



## 3.3 Đánh cắp dữ liệu nhạy cảm

Ví dụ:

* Thông tin tài khoản ngân hàng.
* Lịch sử giao dịch.
* Dữ liệu khách hàng.
* Thông tin tài chính.



## 3.4 Mất uy tín hệ thống

Nếu nhiều tài khoản bị chiếm quyền:

* Mất niềm tin khách hàng.
* Thiệt hại tài chính.
* Vi phạm quy định bảo mật.



# 4. Đánh giá cơ chế Revoke Token hiện tại

## 4.1 Ưu điểm

Cơ chế Revoke Token giúp:

* Thu hồi Refresh Token khi đăng xuất.
* Ngăn token bị sử dụng tiếp sau khi bị xóa.
* Tăng khả năng kiểm soát phiên đăng nhập.



## 4.2 Hạn chế

### Chỉ thu hồi token đã biết

Nếu hacker đã lấy được Refresh Token trước khi người dùng logout:

```text
User logout
↓
Token bị revoke
```

nhưng hacker đã sử dụng token trước đó để lấy Refresh Token mới:

```text
Token cũ
↓
Refresh
↓
Token mới
```

thì token mới vẫn còn hiệu lực.



### Không phát hiện hành vi bất thường

Ví dụ:

```text
User đăng nhập tại Hà Nội
5 phút sau xuất hiện refresh tại Mỹ
```

Hệ thống revoke đơn thuần không phát hiện được sự bất thường này.



### Không bảo vệ khi token bị sao chép

Nếu cùng một Refresh Token được sử dụng ở nhiều nơi:

```text
Laptop
Điện thoại
Máy của hacker
```

hệ thống có thể không nhận ra.



# 5. Chiến lược bảo vệ nâng cao

## 5.1 Lưu trữ Refresh Token bằng HTTP-Only Cookie

### Giải pháp

Lưu Refresh Token trong Cookie:

```text
HttpOnly
Secure
SameSite=Strict
```

Ví dụ:

```http
Set-Cookie:
refreshToken=abc123;
HttpOnly;
Secure;
SameSite=Strict
```

### Lợi ích

* JavaScript không thể đọc token.
* Giảm nguy cơ XSS.
* An toàn hơn LocalStorage.



## 5.2 Sử dụng HTTPS bắt buộc

### Giải pháp

Toàn bộ hệ thống chỉ cho phép:

```text
HTTPS
```

### Lợi ích

* Mã hóa dữ liệu truyền tải.
* Chống nghe lén.
* Chống MITM.



## 5.3 Rotating Refresh Token

### Giải pháp

Mỗi lần Refresh Token được sử dụng:

```text
Refresh Token cũ
↓
Cấp Access Token mới
↓
Cấp Refresh Token mới
↓
Vô hiệu hóa Refresh Token cũ
```

### Lợi ích

Nếu hacker sử dụng Refresh Token cũ:

```text
Token đã bị vô hiệu hóa
```

hệ thống sẽ phát hiện ngay.

Đây là cơ chế được sử dụng rộng rãi trong các hệ thống ngân hàng và OAuth 2.0 hiện đại.



## 5.4 Theo dõi thiết bị và deviceId

Mỗi Refresh Token gắn với:

```text
deviceId
```

Ví dụ:

```text
Laptop
Điện thoại
Máy tính bảng
```

Nếu phát hiện Refresh Token được dùng từ thiết bị lạ:

* Yêu cầu xác thực lại.
* Gửi cảnh báo bảo mật.
* Thu hồi token.



## 5.5 Phát hiện hành vi bất thường

Hệ thống theo dõi:

* Địa chỉ IP.
* Quốc gia.
* Thiết bị.
* Tần suất refresh.

Ví dụ:

```text
10:00 Hà Nội
10:03 New York
```

Hệ thống có thể:

* Khóa phiên.
* Yêu cầu xác thực lại.
* Gửi email cảnh báo.



## 5.6 Danh sách đen (Blacklist)

Khi Refresh Token bị nghi ngờ:

```text
Token
↓
Đưa vào Blacklist
```

Hệ thống từ chối mọi yêu cầu sử dụng token đó.



# 6. Kết luận

Refresh Token giúp cải thiện trải nghiệm người dùng nhưng đồng thời cũng là mục tiêu tấn công có giá trị cao. Nếu Refresh Token bị đánh cắp, kẻ tấn công có thể liên tục tạo Access Token mới và duy trì quyền truy cập trái phép trong thời gian dài.

Cơ chế Revoke Token truyền thống là cần thiết nhưng chưa đủ để chống lại các hình thức tấn công hiện đại. Trong môi trường sản phẩm thực tế, cần kết hợp nhiều lớp bảo vệ như:

* HTTP-Only SameSite Cookies.
* HTTPS bắt buộc.
* Rotating Refresh Token.
* DeviceId.
* Phát hiện hành vi bất thường.
* Blacklist Token.

Sự kết hợp các biện pháp trên sẽ giúp nâng cao đáng kể khả năng bảo vệ hệ thống, giảm thiểu nguy cơ chiếm đoạt tài khoản và đảm bảo an toàn cho người dùng.