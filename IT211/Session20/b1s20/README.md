## 1. Phân tích Khác biệt Cốt lõi giữa Access Token và Refresh Token

| Tiêu chí | Access Token | Refresh Token |
| :--- | :--- | :--- |
| **Mục đích** | **Ủy quyền (Authorization):** Được đính kèm vào Header (`Authorization: Bearer <token>`) trong mỗi request để chứng minh danh tính và quyền hạn (Roles) của nhân sự khi truy cập API bảo mật. | **Duy trì phiên (Session Management):** Dùng để gửi lên endpoint `/api/auth/refresh` nhằm xin cấp mới một Access Token khác khi cái cũ hết hạn, giúp nhân sự không phải đăng nhập lại từ đầu. |
| **Vòng đời** | **Ngắn (Short-lived):** Thường cấu hình từ 15 phút đến 1 tiếng (trong hệ thống này là **15 phút**). Vòng đời ngắn giúp giảm thiểu tối đa cửa sổ bất hợp pháp nếu token bị rò rỉ. | **Dài (Long-lived):** Thường kéo dài từ vài ngày đến vài tuần (trong hệ thống này là **7 ngày**) nhằm cân bằng giữa tính bảo mật và trải nghiệm tiện lợi cho người dùng. |
| **Lưu trữ an toàn (Client)** | **Memory / Application State:** Nên lưu trong biến cục bộ hoặc bộ nhớ tạm (State) của ứng dụng Single Page App (React, Angular, Vue...). Tuyệt đối **không** lưu ở `localStorage` vì dễ bị tấn công **XSS** đánh cắp qua mã độc JavaScript. | **HttpOnly Cookie:** Bắt buộc lưu trong Cookie kèm các thuộc tính `HttpOnly`, `Secure`, và `SameSite=Strict`. Cờ `HttpOnly` chặn hoàn toàn script phía Client đọc token, phòng chống XSS hiệu quả. |


## 2. Phân tích Rủi ro và Cơ chế Phòng ngự dựa trên Thiết kế Cơ sở dữ liệu

### 2.1. Rủi ro khi hệ thống bị lộ một trong hai loại Token
* **Nếu lộ Access Token:** Kẻ tấn công có thể mạo danh nhân viên để thao túng các API nghiệp vụ trong phạm vi quyền hạn (Roles) được nhúng bên trong token. Tuy nhiên, nhờ vòng đời cực ngắn (**15 phút**), thiệt hại được giới hạn tối đa và lỗ hổng sẽ tự động đóng lại khi token hết hạn.
* **Nếu lộ Refresh Token:** Đây là rủi ro **nghiêm trọng**. Kẻ tấn công có thể liên tục tạo ra các Access Token mới để chiếm quyền truy cập hệ thống suốt **7 ngày** liên tục mà không cần biết mật khẩu của nhân sự, trừ khi có cơ chế thu hồi chủ động.

### 2.2. Cơ chế phòng ngự và xử lý rủi ro từ thiết kế DB (Cờ `revoked` và `expired`)
Mặc dù kiến trúc JWT hướng tới việc kiểm tra không trạng thái (Stateless), việc lưu trạng thái token vào bảng `Token` với hai cờ `revoked` và `expired` đóng vai trò là "chốt chặn an toàn" vô cùng quan trọng:

* **Chặn đứng Refresh Token bị lộ (Endpoint `/api/auth/refresh`):** Khi nhận yêu cầu cấp mới token, hệ thống không chỉ kiểm tra tính hợp lệ của chuỗi JWT (chữ ký, thời gian hết hạn) mà bắt buộc phải truy vấn DB để kiểm tra trạng thái cờ `revoked`. Nếu phát hiện có dấu hiệu bất thường hoặc nhân viên báo cáo mất tài khoản, quản trị viên chỉ cần cập nhật cờ `revoked = true` trong cơ sở dữ liệu. Ngay lập tức, Refresh Token đó sẽ bị vô hiệu hóa dù thời hạn 7 ngày trên chuỗi mã hóa vẫn còn.
* **Cưỡng chế Đăng xuất toàn diện và vô hiệu hóa tức thì (Endpoint `/api/auth/logout`):**
  Thông thường với JWT Stateless thuần túy, khi người dùng bấm Đăng xuất, Access Token cũ vẫn có thể sử dụng được cho đến khi tự hết hạn. Tuy nhiên, hệ thống này đã xử lý triệt để bằng cách áp dụng **Java Stream API**:
    1. Quét qua danh sách các token còn hiệu lực của nhân viên đó.
    2. Cập nhật đồng loạt các cờ `revoked = true` và `expired = true` trong DB.
    3. Xóa thông tin trong `SecurityContextHolder`.
* **Sức mạnh của Filter đối soát DB (`OncePerRequestFilter`):**
  Tại mỗi request gửi đến API nghiệp vụ, bộ lọc (Filter) sẽ trích xuất Access Token và kiểm tra chéo với bảng `Token`. Do đó, ngay sau khi nhân viên bấm Đăng xuất, dù kẻ tấn công có đang nắm giữ Access Token còn hạn (trong phạm vi 15 phút), request của chúng vẫn sẽ bị hệ thống chặn đứng và trả về lỗi `401 Unauthorized` vì cờ `revoked` trong DB đã kích hoạt thành `true`.