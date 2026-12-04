# TEST CASE

# Test Case 01 - Cấp chứng chỉ thành công

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC01 |
| Chức năng | Issue Certificate |
| API | POST /api/certificates |
| Điều kiện | User và Course tồn tại |
| Input | userId = 1, courseId = 1 |
| Kết quả mong đợi | HTTP 200, Certificate được tạo với trạng thái ACTIVE, expiryDate = issueDate + 1 năm |

---

# Test Case 02 - Cấp chứng chỉ với User không tồn tại

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC02 |
| Chức năng | Issue Certificate |
| API | POST /api/certificates |
| Điều kiện | User không tồn tại |
| Input | userId = 999, courseId = 1 |
| Kết quả mong đợi | HTTP 404, thông báo "User not found" |

---

# Test Case 03 - Cấp chứng chỉ với Course không tồn tại

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC03 |
| Chức năng | Issue Certificate |
| API | POST /api/certificates |
| Điều kiện | Course không tồn tại |
| Input | userId = 1, courseId = 999 |
| Kết quả mong đợi | HTTP 404, thông báo "Course not found" |

---

# Test Case 04 - Tra cứu chứng chỉ hợp lệ

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC04 |
| Chức năng | Lookup Certificate |
| API | GET /api/certificates/{certificateCode} |
| Điều kiện | Certificate còn hiệu lực |
| Input | certificateCode hợp lệ |
| Kết quả mong đợi | HTTP 200, trạng thái ACTIVE, message = "Certificate is valid" |

---

# Test Case 05 - Tra cứu chứng chỉ không tồn tại

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC05 |
| Chức năng | Lookup Certificate |
| API | GET /api/certificates/{certificateCode} |
| Điều kiện | Certificate không tồn tại |
| Input | certificateCode = CERT-XXXXXXX |
| Kết quả mong đợi | HTTP 404, thông báo "Certificate not found" |

---

# Test Case 06 - Tra cứu chứng chỉ đã hết hạn

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC06 |
| Chức năng | Lookup Certificate |
| API | GET /api/certificates/{certificateCode} |
| Điều kiện | expiryDate < ngày hiện tại |
| Input | certificateCode đã hết hạn |
| Kết quả mong đợi | HTTP 400, thông báo "Certificate expired" |

---

# Test Case 07 - Tra cứu chứng chỉ đã bị thu hồi

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC07 |
| Chức năng | Lookup Certificate |
| API | GET /api/certificates/{certificateCode} |
| Điều kiện | status = REVOKED |
| Input | certificateCode đã bị thu hồi |
| Kết quả mong đợi | HTTP 400, thông báo "Certificate revoked" |

---

# Test Case 08 - Thu hồi chứng chỉ thành công

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC08 |
| Chức năng | Revoke Certificate |
| API | PUT /api/certificates/{id}/revoke |
| Điều kiện | Certificate tồn tại |
| Input | id = 1, reason = "Academic fraud" |
| Kết quả mong đợi | HTTP 200, trạng thái chuyển sang REVOKED |

---

# Test Case 09 - Thu hồi chứng chỉ không tồn tại

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC09 |
| Chức năng | Revoke Certificate |
| API | PUT /api/certificates/{id}/revoke |
| Điều kiện | Certificate không tồn tại |
| Input | id = 999 |
| Kết quả mong đợi | HTTP 404, thông báo "Certificate not found" |

---

# Test Case 10 - Người dùng không có quyền cấp chứng chỉ

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC10 |
| Chức năng | Authorization |
| API | POST /api/certificates |
| Điều kiện | Đăng nhập bằng USER |
| Input | userId = 1, courseId = 1 |
| Kết quả mong đợi | HTTP 403 Forbidden |

---

# Test Case 11 - Người dùng không có quyền thu hồi chứng chỉ

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC11 |
| Chức năng | Authorization |
| API | PUT /api/certificates/{id}/revoke |
| Điều kiện | Đăng nhập bằng USER |
| Input | id = 1 |
| Kết quả mong đợi | HTTP 403 Forbidden |

---

# Test Case 12 - Public tra cứu chứng chỉ

| Thuộc tính | Nội dung |
|------------|----------|
| ID | TC12 |
| Chức năng | Lookup Certificate |
| API | GET /api/certificates/{certificateCode} |
| Điều kiện | Không đăng nhập |
| Input | certificateCode hợp lệ |
| Kết quả mong đợi | HTTP 200, trả về thông tin chứng chỉ |

---