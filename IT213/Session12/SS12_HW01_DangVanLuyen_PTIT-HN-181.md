Bài 1: Phân Tích & Lựa Chọn Phương Thức Truyền Tải (Transport) Cho MCP Server
1. Ma trận so sánh Stdio Transport và SSE Transport
   Tiêu chí	Stdio Transport	SSE Transport
   Kênh truyền thông vật lý	Giao tiếp trực tiếp thông qua Standard Input (stdin) và Standard Output (stdout) của một process. MCP Client khởi chạy MCP Server dưới dạng process con và trao đổi message qua pipe.	Giao tiếp thông qua HTTP/HTTPS, trong đó SSE (Server-Sent Events) cung cấp một kết nối HTTP lâu dài để server gửi dữ liệu/event về client.
   Phạm vi triển khai mạng	Chủ yếu dành cho local machine, khi MCP Client và MCP Server chạy trên cùng máy hoặc trong cùng môi trường process/container có thể kết nối stdin/stdout. Không phù hợp cho giao tiếp giữa các máy qua mạng.	Phù hợp cho distributed/network deployment, khi MCP Client và MCP Server chạy trên các máy chủ khác nhau, các container hoặc các cluster Kubernetes khác nhau.
   Độ trễ (Latency)	Rất thấp vì dữ liệu đi qua pipe của hệ điều hành, không cần TCP/IP, HTTP request routing hoặc network infrastructure. Phù hợp với các tác vụ local cần phản hồi nhanh.	Thường cao hơn Stdio do phải đi qua TCP/IP và HTTP/HTTPS, có thêm network latency, connection management và serialization. Tuy nhiên SSE vẫn phù hợp cho kết nối thời gian thực và streaming qua mạng.
   Mức độ phức tạp bảo mật (Security / Auth overhead)	Thấp, vì communication diễn ra cục bộ và không cần expose endpoint ra network. Không phải xử lý TLS, API Gateway, firewall hoặc network authentication ở tầng transport. Tuy nhiên process vẫn phải được kiểm soát quyền truy cập filesystem/database.	Cao hơn, vì endpoint được expose qua mạng nên cần HTTPS/TLS, authentication/authorization, API key hoặc OAuth tùy kiến trúc. Có thể cần firewall, reverse proxy, API Gateway, rate limiting và các cơ chế bảo vệ endpoint.
2. Lựa chọn Transport cho từng kịch bản
   Kịch bản A – Local IDE Tooling

Lựa chọn tối ưu: Stdio Transport

Kịch bản này có đặc điểm MCP Client (Cursor/Antigravity) và MCP Server Java đều chạy trực tiếp trên máy tính cá nhân của lập trình viên. MCP Server chỉ cần truy cập PostgreSQL local để đọc database schema và hỗ trợ sinh SQL an toàn.

Stdio là lựa chọn phù hợp nhất vì:

MCP Client có thể trực tiếp khởi chạy MCP Server Java dưới dạng một process local.
Hai thành phần giao tiếp thông qua stdin/stdout, không cần mở HTTP endpoint.
Không cần expose MCP Server ra mạng nội bộ hoặc Internet.
Không phải triển khai TLS, API Gateway hay cơ chế authentication qua network.
Latency rất thấp, phù hợp với thao tác tương tác trực tiếp trong IDE.
Giảm đáng kể độ phức tạp của hạ tầng và cấu hình.
Giới hạn phạm vi truy cập MCP Server trên chính máy developer, giúp giảm attack surface.

Đặc biệt, database PostgreSQL cũng là tài nguyên cục bộ, vì vậy việc sử dụng một transport network như SSE sẽ không mang lại lợi ích đáng kể.

Nếu chọn SSE thay cho Stdio:

Phải chạy MCP Server như một HTTP server và expose một endpoint.
Phải quản lý port, HTTP connection và có thể phải cấu hình authentication/TLS.
Tăng attack surface vì MCP Server có thể trở thành một network endpoint.
Tăng độ trễ do phải đi qua TCP/IP và HTTP thay vì pipe local.
Phức tạp hóa việc cấu hình IDE và môi trường phát triển.
Phát sinh thêm tài nguyên và thành phần hạ tầng nhưng không mang lại lợi ích đáng kể vì toàn bộ hệ thống vốn đã chạy trên cùng một máy.

=> Kết luận: Stdio là lựa chọn tối ưu cho Kịch bản A vì đây là mô hình local process-to-process communication.

Kịch bản B – Cloud Multi-Tenant Microservices

Lựa chọn tối ưu: SSE Transport

Trong kịch bản này, MCP Client nằm trong cụm Kubernetes của hệ thống CSKH, trong khi MCP Server quản lý GPS Tracker lại chạy trên Cloud của đối tác vận tải bên thứ ba.

Hai hệ thống nằm trên các môi trường mạng độc lập nên cần một transport có khả năng giao tiếp qua network. SSE phù hợp hơn Stdio vì:

MCP Client và MCP Server nằm trên các máy chủ khác nhau.
MCP Server cần được expose thành một network endpoint để hệ thống CSKH có thể kết nối.
HTTP/HTTPS phù hợp với môi trường cloud và Kubernetes.
SSE hỗ trợ kết nối lâu dài và server có thể streaming dữ liệu/event theo thời gian thực.
Có thể triển khai HTTPS/TLS để mã hóa dữ liệu GPS trên đường truyền.
Có thể kết hợp authentication/authorization, API Gateway, firewall và các chính sách network security.
Phù hợp với mô hình microservices và giao tiếp giữa các hệ thống thuộc các tổ chức khác nhau.

Đối với dữ liệu GPS Tracker thời gian thực, khả năng duy trì kết nối và server-to-client streaming của SSE là một lợi thế.

Nếu chọn Stdio thay cho SSE:

Stdio chỉ phù hợp khi MCP Client có thể trực tiếp khởi chạy MCP Server trên cùng môi trường hoặc process boundary phù hợp.
MCP Client trong Kubernetes không thể đơn giản sử dụng stdin/stdout để giao tiếp với MCP Server đang chạy trên server Cloud của đối tác.
Muốn dùng Stdio trong trường hợp này phải tạo thêm một process/bridge trung gian hoặc cơ chế tunneling đặc biệt.
Kiến trúc trở nên phức tạp và đi ngược mục tiêu giao tiếp network-native.
Có thể phát sinh thêm proxy/bridge, tài nguyên compute và cơ chế quản lý process.
Không tận dụng được các cơ chế bảo mật network tiêu chuẩn như HTTPS/TLS, API Gateway và authentication ở HTTP layer.

=> Kết luận: SSE là lựa chọn phù hợp cho Kịch bản B vì đây là mô hình distributed client-server communication qua mạng, đặc biệt khi hai bên thuộc hai hệ thống cloud độc lập.

Kịch bản C – Local Automated Testing Suite

Lựa chọn tối ưu: Stdio Transport

Ứng dụng Spring Boot và MCP Server đều chạy trên máy tính của QA Tester, đồng thời MCP Server cần thao tác trực tiếp với thư mục local:

C:/test-reports/

Stdio phù hợp nhất vì:

MCP Client và MCP Server đều nằm trên cùng máy.
MCP Server cần truy cập filesystem local.
Không cần expose filesystem tool thông qua một network endpoint.
Không cần HTTP server, port, TLS hoặc API Gateway.
Giảm attack surface vì MCP Server không phải mở cổng mạng.
Latency thấp, phù hợp với việc đọc/ghi file log trong quá trình automated testing.
Cấu hình đơn giản và tinh gọn.
Việc giới hạn MCP Server chỉ được truy cập thư mục C:/test-reports/ có thể được kiểm soát ngay ở tầng application.

Nếu chọn SSE thay cho Stdio:

Phải khởi chạy MCP Server như một HTTP server và mở network endpoint trên máy QA.
Phải quản lý port và lifecycle của HTTP server.
Nếu endpoint có khả năng đọc/ghi filesystem, việc expose endpoint ra network làm tăng rủi ro bảo mật.
Có nguy cơ một client không được phép truy cập vào tool đọc/ghi file nếu authentication/authorization không được thiết kế chặt chẽ.
Phải bổ sung TLS/authentication nếu endpoint có khả năng bị truy cập qua mạng.
Tăng latency và resource overhead không cần thiết.
Đây là trường hợp local communication nên SSE sẽ là một lựa chọn over-engineering.

=> Kết luận: Stdio là lựa chọn tối ưu cho Kịch bản C vì ứng dụng và MCP Server đều chạy local, đồng thời tool cần truy cập trực tiếp filesystem của máy QA.

3. Tổng hợp lựa chọn
   Kịch bản	Môi trường	Transport tối ưu	Lý do chính
   A – Local IDE Tooling	IDE và MCP Server trên cùng máy developer	Stdio	Local communication, latency thấp, không cần expose network endpoint
   B – Cloud Multi-Tenant Microservices	MCP Client và MCP Server ở hai cloud/network khác nhau	SSE	Cần giao tiếp qua network, HTTPS/TLS, authentication và streaming thời gian thực
   C – Local Automated Testing Suite	Spring Boot và MCP Server trên cùng máy QA	Stdio	Local filesystem access, đơn giản, an toàn và không cần HTTP/network
4. Kết luận

Nguyên tắc lựa chọn transport là:

Stdio: ưu tiên khi MCP Client và MCP Server cùng chạy trên một máy/môi trường local, cần latency thấp và muốn giảm tối đa network/security overhead.
SSE: ưu tiên khi MCP Client và MCP Server nằm ở các môi trường hoặc máy chủ khác nhau, cần giao tiếp qua network và có nhu cầu streaming dữ liệu theo thời gian thực.

Do đó, lựa chọn cuối cùng cho ba bài toán của RikkeiExpress là:

Kịch bản A → Stdio
Kịch bản B → SSE
Kịch bản C → Stdio

Việc lựa chọn đúng transport giúp tránh cả hai dạng lãng phí: dùng SSE cho local communication sẽ làm tăng độ phức tạp và attack surface không cần thiết; ngược lại, dùng Stdio cho distributed communication sẽ không đáp ứng được yêu cầu kết nối giữa các máy chủ và buộc phải bổ sung các lớp bridge/tunneling phức tạp.