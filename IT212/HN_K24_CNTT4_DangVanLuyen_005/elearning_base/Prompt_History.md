# Giai đoạn 1 - Phân tích yêu cầu

## Prompt 01 - Phân tích yêu cầu khách hàng

### Mục tiêu

Phân tích email của khách hàng để xác định yêu cầu nghiệp vụ cần phát triển.

### Prompt

```text
Bạn là Business Analyst.

Đọc email yêu cầu của khách hàng.

Hãy phân tích:

- Mục tiêu chức năng
- Actors
- Các nghiệp vụ chính
- Điều kiện xử lý
- Business Rules
- Các trường hợp ngoại lệ

Không viết code.
```

### Kết quả mong đợi

- Xác định chức năng Certificate Management.
- Xác định Actor gồm Admin và User.
- Xác định ba nghiệp vụ chính:
    - Issue Certificate
    - Lookup Certificate
    - Revoke Certificate
- Xác định các Business Rules của hệ thống.

---

## Prompt 02 - Phân tích Base Code

### Mục tiêu

Hiểu kiến trúc của Base Code trước khi bổ sung chức năng mới.

### Prompt

```text
Đọc Base Code Spring Boot của hệ thống E-Learning.

Phân tích:

- Package
- Entity
- Repository
- Service
- Controller
- Security

Đề xuất các thành phần cần bổ sung để xây dựng Certificate Management mà không làm ảnh hưởng các chức năng hiện có.
```

### Kết quả mong đợi

AI xác định cần bổ sung:

- Certificate Entity
- CertificateStatus Enum
- CertificateRepository
- CertificateService
- CertificateController
- DTO
- Cập nhật GlobalExceptionHandler

---

# Giai đoạn 2 - Thiết kế SRS

## Prompt 03 - Thiết kế Entity

### Mục tiêu

Thiết kế Entity Certificate.

### Prompt

```text
Dựa trên Entity User và Course hiện có.

Thiết kế Entity Certificate.

Yêu cầu:

- Sử dụng JPA Annotation.
- Quan hệ ManyToOne với User.
- Quan hệ ManyToOne với Course.
- certificateCode là duy nhất.
- issueDate
- expiryDate
- status
- revokedAt
- revokeReason
- createdAt
- updatedAt

Giải thích ý nghĩa của từng trường dữ liệu.
```

### Kết quả mong đợi

Thiết kế Entity phù hợp với mô hình dữ liệu và đáp ứng yêu cầu nghiệp vụ.

---

## Prompt 04 - Thiết kế Business Rules

### Mục tiêu

Xây dựng các quy tắc nghiệp vụ.

### Prompt

```text
Xây dựng Business Rules cho chức năng Certificate Management.

Bao gồm:

- Quy tắc cấp chứng chỉ.
- Quy tắc thu hồi.
- Quy tắc hết hạn.
- Quy tắc tra cứu.
- Quy tắc phân quyền.
```

### Kết quả mong đợi

Business Rules đầy đủ để đưa vào tài liệu SRS.

---

## Prompt 05 - Thiết kế thuật toán

### Mục tiêu

Thiết kế thuật toán tra cứu chứng chỉ.

### Prompt

```text
Viết pseudo code cho chức năng Lookup Certificate.

Các trường hợp:

- Certificate không tồn tại.
- Certificate đã bị thu hồi.
- Certificate hết hạn.
- Certificate hợp lệ.
```

### Kết quả mong đợi

Pseudo code phản ánh đúng yêu cầu nghiệp vụ trong đề bài.

---

## Prompt 06 - Thiết kế REST API

### Mục tiêu

Thiết kế các REST API.

### Prompt

```text
Thiết kế REST API cho Certificate Management.

Bao gồm:

POST /api/certificates

GET /api/certificates/{certificateCode}

PUT /api/certificates/{id}/revoke

Mô tả:

- URL
- HTTP Method
- Request
- Response
- HTTP Status
- Authorization
```

### Kết quả mong đợi

Danh sách API đầy đủ để triển khai trong Controller.

---

## Prompt 07 - Hoàn thiện tài liệu SRS

### Mục tiêu

Sinh tài liệu SRS hoàn chỉnh.

### Prompt

```text
Viết tài liệu SRS cho Certificate Management.

Bao gồm:

- Introduction
- Scope
- Actors
- Business Rules
- Functional Requirements
- Non Functional Requirements
- Data Design
- Entity Relationship
- State Machine
- REST API Specification
- Authorization
- Pseudo Code
```

### Kết quả mong đợi

Hoàn thành tài liệu SRS đáp ứng yêu cầu của đề bài.

---

# Giai đoạn 3 - Sinh mã nguồn

## Prompt 08 - Sinh Entity

### Mục tiêu

Sinh lớp Entity.

### Prompt

```text
Sinh mã nguồn Certificate.java.

Yêu cầu:

- Sử dụng JPA Annotation.
- Quan hệ ManyToOne với User.
- Quan hệ ManyToOne với Course.
- Có đầy đủ các trường theo SRS.
```

### Kết quả mong đợi

Hoàn thành Entity Certificate.

---

## Prompt 09 - Sinh Enum

### Mục tiêu

Sinh Enum trạng thái.

### Prompt

```text
Sinh CertificateStatus.

Bao gồm:

ACTIVE

EXPIRED

REVOKED

Sử dụng EnumType.STRING.
```

### Kết quả mong đợi

Hoàn thành Enum trạng thái của chứng chỉ.

---

## Prompt 10 - Sinh Repository

### Mục tiêu

Tạo Repository.

### Prompt

```text
Sinh CertificateRepository.

Yêu cầu:

extends JpaRepository.

Có các phương thức:

findByCertificateCode()

existsByCertificateCode()
```

### Kết quả mong đợi

Repository phục vụ tra cứu và kiểm tra mã chứng chỉ.

---

## Prompt 11 - Sinh DTO

### Mục tiêu

Tạo các lớp Request và Response.

### Prompt

```text
Sinh các DTO.

Bao gồm:

IssueCertificateRequest

RevokeCertificateRequest

CertificateResponse

CertificateLookupResponse

Sử dụng Validation Annotation cho dữ liệu đầu vào.
```

### Kết quả mong đợi

Hoàn thành các lớp DTO phục vụ API.

---

## Prompt 12 - Sinh Service

### Mục tiêu

Xây dựng tầng nghiệp vụ.

### Prompt

```text
Sinh CertificateService và CertificateServiceImpl.

Triển khai:

Issue Certificate

Lookup Certificate

Revoke Certificate

Generate Certificate Code

Mapping DTO

Kiểm tra:

- User tồn tại
- Course tồn tại
- Certificate tồn tại
- Certificate hết hạn
- Certificate bị revoke

Sử dụng BusinessException để xử lý lỗi.
```

### Kết quả mong đợi

Hoàn thành toàn bộ logic nghiệp vụ của Certificate Management.

---

## Prompt 13 - Sinh Controller

### Mục tiêu

Xây dựng REST Controller.

### Prompt

```text
Sinh CertificateController.

Bao gồm:

POST /api/certificates

GET /api/certificates/{certificateCode}

PUT /api/certificates/{id}/revoke

Trả về ApiResponse.

Áp dụng phân quyền:

POST: ADMIN

PUT: ADMIN

GET: Public
```

### Kết quả mong đợi

Hoàn thành các REST API theo tài liệu SRS.

---

# Giai đoạn 4 - Exception Handling

## Prompt 14 - Xử lý BusinessException

### Mục tiêu

Chuẩn hóa xử lý lỗi của hệ thống.

### Prompt

```text
Thiết kế các Exception cho chức năng Certificate Management.

Ưu tiên tận dụng BusinessException có sẵn trong Base Code để giảm số lượng class mới.

Nếu Base Code chưa có BusinessException thì sinh:

- CertificateNotFoundException
- CertificateExpiredException
- CertificateRevokedException

Cập nhật GlobalExceptionHandler để trả về JSON thống nhất.
```

### Kết quả mong đợi

Hệ thống trả về mã lỗi 400, 403 và 404 đúng yêu cầu.

---

# Giai đoạn 5 - Kiểm thử

## Prompt 15 - Kiểm tra toàn bộ dự án

### Mục tiêu

Đánh giá lại toàn bộ chức năng sau khi hoàn thành.

### Prompt

```text
Kiểm tra toàn bộ project.

Đánh giá:

- Compile thành công
- Không lỗi import
- Entity Mapping đúng
- Repository hoạt động đúng
- Service đúng Business Rules
- Controller đúng API Specification
- Phân quyền chính xác
- Exception hoạt động đúng
- Không ảnh hưởng các chức năng hiện có
```

### Kết quả mong đợi

Xác nhận chức năng Certificate Management đáp ứng đầy đủ yêu cầu của đề bài và có thể triển khai trên Base Code hiện tại.

---

## Prompt 16 - Debug và kiểm tra Build

### Mục tiêu

Kiểm tra project sau khi tích hợp chức năng mới.

### Prompt

```text
Kiểm tra toàn bộ project sau khi thêm chức năng Certificate Management.

Đánh giá:

- Compile thành công.
- Không lỗi import.
- Không lỗi JPA Mapping.
- Không lỗi Dependency Injection.
- Không lỗi Security Configuration.
- Không lỗi Bean.
- Đề xuất cách sửa nếu có lỗi phát sinh trong quá trình build.
```

### Kết quả mong đợi

- Project build thành công.
- Các API hoạt động đúng.
- Không ảnh hưởng các chức năng cũ.