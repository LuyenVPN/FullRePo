# VẬN DỤNG CƠ BẢN - TẠO JWT CƠ BẢN: HỆ THỐNG ĐẶT VÉ RẠP PHIM

## 1. Mô tả bài toán

Trong hệ thống đặt vé rạp phim trực tuyến, người dùng cần đăng nhập trước khi thực hiện các chức năng như đặt vé, chọn ghế, xem lịch sử giao dịch hoặc quản lý tài khoản. Sau khi đăng nhập thành công, hệ thống sẽ tạo ra một JSON Web Token (JWT) để xác thực danh tính của người dùng trong các lần gửi yêu cầu tiếp theo.

JWT đóng vai trò như một "vé điện tử", chứa các thông tin cần thiết để hệ thống nhận diện người dùng mà không cần lưu trạng thái phiên làm việc trên server. Trong bài toán này, JWT được yêu cầu lưu trữ các thông tin:

* userId: mã định danh người dùng.
* roles: vai trò của người dùng trong hệ thống.
* subject: email hoặc tên đăng nhập của người dùng.
* issuedAt: thời điểm phát hành token.
* expiration: thời điểm hết hạn token.

Ngoài ra, token cần được ký bằng thuật toán HS256 để đảm bảo tính toàn vẹn dữ liệu và chống giả mạo.



## 2. Phân tích nguyên nhân lỗi

Chương trình ban đầu tạo JWT thành công và in ra chuỗi token. Tuy nhiên khi thực hiện bước xác minh token, hệ thống lại báo lỗi:

```text
Invalid JWT
```

Nguyên nhân xuất phát từ việc sử dụng hai Secret Key khác nhau trong quá trình ký và xác thực JWT.

Khi tạo JWT, chương trình sử dụng:

```java
Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
```

Secret Key này được dùng để tạo chữ ký số (Signature) cho JWT.

Tuy nhiên khi xác thực token, chương trình lại tạo một Secret Key mới:

```java
Key differentKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
```

và sử dụng key mới này để kiểm tra chữ ký của JWT.

Do mỗi lần gọi:

```java
Keys.secretKeyFor(SignatureAlgorithm.HS256)
```

thư viện sẽ sinh ra một Secret Key hoàn toàn ngẫu nhiên nên:

* key ≠ differentKey
* Chữ ký được tạo ra từ key không thể xác thực bằng differentKey.

JWT được cấu tạo bởi ba thành phần:

```text
Header.Payload.Signature
```

Trong đó phần Signature được sinh ra dựa trên:

* Header
* Payload
* Secret Key

Khi server xác thực JWT, thư viện JJWT sẽ tính toán lại Signature từ Header, Payload và Secret Key hiện tại. Nếu Secret Key không giống với key đã dùng để ký ban đầu thì Signature tính lại sẽ khác Signature lưu trong token.

Kết quả là thư viện JJWT sẽ phát sinh ngoại lệ xác thực chữ ký và kết luận token không hợp lệ.



## 3. Mối liên hệ giữa quy trình tạo và xác minh JWT

Quy trình hoạt động đúng của JWT gồm các bước:

### Bước 1: Tạo JWT

Server nhận thông tin đăng nhập hợp lệ và tạo JWT chứa các claims của người dùng.

### Bước 2: Ký JWT

JWT được ký bằng một Secret Key bí mật.

### Bước 3: Gửi JWT cho Client

Client lưu JWT và gửi lại trong các request tiếp theo.

### Bước 4: Xác minh JWT

Server sử dụng chính Secret Key đã dùng để ký token để xác minh tính hợp lệ của JWT.

### Bước 5: Trích xuất thông tin

Sau khi xác minh thành công, hệ thống có thể đọc các thông tin:

* userId
* roles
* subject

để thực hiện phân quyền và xử lý nghiệp vụ.

Nếu Secret Key dùng để xác minh khác với Secret Key dùng để ký thì bước xác minh sẽ thất bại và JWT bị từ chối.



## 4. Giải pháp khắc phục

Để JWT hoạt động chính xác cần:

* Sử dụng cùng một Secret Key cho cả quá trình ký và xác minh.
* Không tạo Secret Key mới khi giải mã token.
* Chỉ parse token sau khi xác minh chữ ký thành công.

Sau khi sửa lỗi, JWT có thể được xác thực thành công và hệ thống có thể đọc được các thông tin:

* Subject: [user@movieticket.com](mailto:user@movieticket.com)
* UserId: 123
* Roles: USER



## 5. Kết luận

Nguyên nhân khiến JWT không hợp lệ là do chương trình sử dụng hai Secret Key khác nhau trong quá trình ký và xác minh token. Điều này làm chữ ký số không khớp và JWT bị từ chối.

Giải pháp là sử dụng cùng một Secret Key cho toàn bộ vòng đời của JWT. Sau khi áp dụng giải pháp này, token được xác thực thành công và các thông tin trong payload có thể được trích xuất phục vụ cho việc xác thực và phân quyền người dùng trong hệ thống đặt vé rạp phim.