1. Bối cảnh bài toán

Hệ thống quản lý dự án có nhiều vai trò:

Product Owner (PO)
Scrum Master (SM)
Developer (DEV)
Tester (QA)

Mỗi vai trò có quyền hạn khác nhau đối với:

Project
Sprint
Task

Ngoài ra có một yêu cầu đặc biệt:

Chỉ người tạo task hoặc PO mới được xóa task
2. Vấn đề cần giải quyết

Hệ thống cần phân quyền không chỉ dựa trên role (PO, SM, DEV, QA) mà còn dựa trên:

Dữ liệu động (taskId)
Người dùng hiện tại (authentication)
Dữ liệu trong database (người tạo task)

Điều này vượt quá khả năng của phân quyền tĩnh đơn giản.

3. So sánh @Secured và @PreAuthorize
   @Secured

@Secured dùng để kiểm tra role đơn giản.

Ví dụ:

@Secured("ROLE_ADMIN")

Đặc điểm:

Chỉ kiểm tra role cố định
Không hỗ trợ logic phức tạp
Không truy cập được tham số method
Không gọi được service

Hạn chế:

Không thể kiểm tra "người tạo task"
Không thể dùng taskId trong điều kiện
Không linh hoạt với nghiệp vụ thực tế
@PreAuthorize

@PreAuthorize sử dụng Spring Expression Language (SpEL) nên mạnh hơn nhiều.

Ví dụ:

@PreAuthorize("hasRole('ADMIN') and #id > 10")

Đặc điểm:

Kiểm tra role (hasRole, hasAnyRole)
Truy cập tham số method (#taskId, #id)
Truy cập user hiện tại (authentication.name)
Gọi được bean Spring (@taskService)
4. Vì sao bài này bắt buộc dùng @PreAuthorize

Yêu cầu nghiệp vụ:

Chỉ người tạo task được xóa task
PO cũng có quyền xóa task

Để xử lý cần:

Lấy taskId từ URL
Lấy user đang đăng nhập
So sánh với dữ liệu trong database (creator)
Hoặc gọi service để kiểm tra quyền

Ví dụ logic:

taskService.getTaskCreator(taskId)
authentication.name
5. Vì sao @Secured không phù hợp

@Secured không thể:

Truy cập taskId
Gọi service
So sánh dữ liệu động
Viết điều kiện logic phức tạp

Do đó không thể đáp ứng yêu cầu:

"chỉ người tạo task mới được xóa"

6. Lý do chọn @PreAuthorize

@PreAuthorize được chọn vì:

Hỗ trợ logic động theo request runtime
Truy cập được tham số method
Tích hợp với Spring Bean (service)
Kiểm tra được dữ liệu trong database
Kết hợp role + business rule