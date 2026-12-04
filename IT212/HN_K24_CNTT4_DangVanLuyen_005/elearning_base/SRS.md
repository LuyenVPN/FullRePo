# Software Requirements Specification (SRS)

# Chức năng: Certificate Management

---

# 1. Giới thiệu

## 1.1 Mục đích

Tài liệu này mô tả yêu cầu phần mềm cho chức năng quản lý chứng chỉ của hệ thống E-Learning.

Sau khi học viên hoàn thành khóa học, quản trị viên có thể cấp chứng chỉ cho học viên. Chứng chỉ có hiệu lực trong vòng 01 năm kể từ ngày cấp.

Ngoài ra quản trị viên có quyền thu hồi chứng chỉ nếu phát hiện học viên vi phạm quy định.

Học viên hoặc bất kỳ ai đều có thể tra cứu chứng chỉ thông qua mã chứng chỉ.

---

## 1.2 Phạm vi

Chức năng bao gồm:

- Cấp chứng chỉ
- Tra cứu chứng chỉ
- Thu hồi chứng chỉ
- Kiểm tra chứng chỉ hết hạn
- Kiểm tra trạng thái chứng chỉ

---

## 1.3 Đối tượng sử dụng

| Actor | Vai trò |
|--------|----------|
| Admin | Cấp và thu hồi chứng chỉ |
| User | Tra cứu chứng chỉ |

---

# 2. Business Rules

## BR-01

Chỉ Admin mới được cấp chứng chỉ.

---

## BR-02

Mỗi chứng chỉ chỉ thuộc về một học viên.

---

## BR-03

Mỗi chứng chỉ chỉ thuộc về một khóa học.

---

## BR-04

Ngày hết hạn được tính:

```
expiryDate = issueDate + 1 năm
```

Không cho phép nhập thủ công.

---

## BR-05

Nếu chứng chỉ đã bị thu hồi thì luôn được xem là không hợp lệ.

---

## BR-06

Nếu chứng chỉ đã hết hạn thì không còn giá trị sử dụng.

---

## BR-07

Mỗi mã chứng chỉ phải là duy nhất.

---

# 3. Functional Requirements

## FR-01 Cấp chứng chỉ

Actor:

Admin

Input

- User
- Course

Output

- Certificate

Luồng xử lý

1. Kiểm tra User tồn tại.
2. Kiểm tra Course tồn tại.
3. Sinh mã chứng chỉ.
4. Lưu ngày cấp.
5. Tự động tính ngày hết hạn sau 1 năm.
6. Trạng thái ACTIVE.
7. Lưu Database.

---

## FR-02 Tra cứu chứng chỉ

Actor

Public

Input

Certificate Code

Output

Thông tin chứng chỉ.

Điều kiện xử lý

Nếu không tồn tại

```
Certificate not found
```

Nếu bị thu hồi

```
Certificate revoked
```

Nếu hết hạn

```
Certificate expired
```

Nếu hợp lệ

```
Certificate valid
```

---

## FR-03 Thu hồi chứng chỉ

Actor

Admin

Input

Certificate Id

Reason

Luồng xử lý

- Tìm chứng chỉ
- Cập nhật trạng thái REVOKED
- Lưu thời gian thu hồi
- Lưu lý do thu hồi

---

# 4. Non Functional Requirements

## Hiệu năng

API tra cứu dưới 2 giây.

---

## Bảo mật & Phân quyền

Hệ thống phân quyền cụ thể cho các API như sau:

- **API Cấp chứng chỉ (Issue Certificate)**: Yêu cầu quyền **ADMIN**.
    - **Lý do**: Để đảm bảo tính minh bạch và giá trị của chứng chỉ, chỉ quản trị viên (những người đại diện cho hệ thống/trường học) mới có thẩm quyền xác nhận một học viên đã đủ điều kiện và cấp chứng chỉ. Người dùng bình thường không thể tự cấp chứng chỉ cho mình.

- **API Thu hồi chứng chỉ (Revoke Certificate)**: Yêu cầu quyền **ADMIN**.
    - **Lý do**: Tương tự như việc cấp phát, việc tước đi chứng chỉ của một học viên do vi phạm quy chế là một nghiệp vụ hệ trọng, yêu cầu sự đánh giá và thao tác từ cấp quản lý.

- **API Tra cứu chứng chỉ (Lookup Certificate)**: Là API **Public** (cho phép tất cả mọi người truy cập không cần đăng nhập).
    - **Lý do**: Mục đích của việc cấp chứng chỉ là để học viên có thể chứng minh năng lực với bên thứ ba (nhà tuyển dụng, đối tác). Do đó, hệ thống cần cung cấp một cổng tra cứu công khai để bất kỳ ai có mã chứng chỉ đều có thể vào kiểm tra tính hợp lệ và xác thực của chứng chỉ đó một cách nhanh chóng.


---

## Database

Sử dụng MySQL.

Sử dụng Spring Data JPA.

---

# 5. Thiết kế dữ liệu

## Entity Certificate

| Field | Type | Note |
|--------|------|------|
| id | Long | Primary Key |
| userId | Long | Foreign Key -> User.id |
| courseId | Long | Foreign Key -> Course.id |
| certificateCode | String | Unique Index |
| issueDate | LocalDate | |
| expiryDate | LocalDate | |
| status | Enum | ACTIVE, EXPIRED, REVOKED |
| revokedAt | LocalDateTime | Nullable |
| revokeReason | String | Nullable |
| createdAt | LocalDateTime | |
| updatedAt | LocalDateTime | |

---

## Quan hệ

User

```
1 ------ n Certificate
```

Course

```
1 ------ n Certificate
```

Certificate

```
n ------ 1 User
```

Certificate

```
n ------ 1 Course
```

---

# 6. Entity Relationship Diagram (ERD)

```
+-----------------------+
|         User          |
+-----------------------+
| PK id                 |
| fullName              |
| email                 |
| ...                   |
+-----------------------+
           1
           |
           | owns
           |
           | n
+-----------------------+
|      Certificate      |
+-----------------------+
| PK id                 |
| FK userId             |
| FK courseId           |
| certificateCode       |
| issueDate             |
| expiryDate            |
| status                |
| revokedAt             |
| revokeReason          |
| createdAt             |
| updatedAt             |
+-----------------------+
           n
           |
           | belongs to
           |
           | 1
+-----------------------+
|        Course         |
+-----------------------+
| PK id                 |
| title                 |
| description           |
| ...                   |
+-----------------------+
```

### Relationship

- Một **User** có thể được cấp nhiều **Certificate**.
- Một **Certificate** chỉ thuộc về một **User**.
- Một **Course** có thể có nhiều **Certificate**.
- Một **Certificate** chỉ thuộc về một **Course**.

---

# 7. Certificate Status

```
ACTIVE
```

Chứng chỉ còn hiệu lực.

```
EXPIRED
```

Chứng chỉ hết hạn sau 01 năm.

```
REVOKED
```

Chứng chỉ bị thu hồi.

---

# 8. State Machine

```
                    +------------------+
                    | Issue Certificate|
                    +------------------+
                              |
                              v
                       +--------------+
                       |    ACTIVE    |
                       +--------------+
                         |          |
      Lookup             |          | Admin Revoke
      (Valid)            |          |
                         |          v
                         |    +---------------+
                         |    |   REVOKED     |
                         |    +---------------+
                         |           |
                         |           |
                         |     Lookup Result
                         |           |
                         |           v
                         |   "Certificate revoked"
                         |
        ExpiryDate < Today
                         |
                         v
                 +---------------+
                 |   EXPIRED     |
                 +---------------+
                         |
                         |
                   Lookup Result
                         |
                         v
                "Certificate expired"
```

### Mô tả trạng thái

| Trạng thái | Mô tả |
|------------|------|
| ACTIVE | Chứng chỉ còn hiệu lực và có thể xác thực. |
| EXPIRED | Chứng chỉ đã hết hạn sau 01 năm kể từ ngày cấp. |
| REVOKED | Chứng chỉ bị Admin thu hồi do vi phạm và không còn hợp lệ. |

### Chuyển trạng thái

| Từ | Điều kiện | Sang |
|----|-----------|------|
| Issue Certificate | Admin cấp chứng chỉ | ACTIVE |
| ACTIVE | Quá ngày hết hạn | EXPIRED |
| ACTIVE | Admin thu hồi | REVOKED |

**Lưu ý:**

- Trạng thái **REVOKED** là trạng thái cuối, chứng chỉ không thể quay lại **ACTIVE**.
- Khi API tra cứu được gọi:
  - Nếu trạng thái là **REVOKED** ⇒ trả về **"Certificate revoked"**.
  - Nếu trạng thái là **EXPIRED** ⇒ trả về **"Certificate expired"**.
  - Nếu trạng thái là **ACTIVE** ⇒ trả về **"Certificate valid"**.

---

# 9. Thuật toán tra cứu

Pseudo Code

```
Input certificateCode

Find certificate by code

IF certificate == null

    return NOT_FOUND

IF certificate.status == REVOKED

    return REVOKED

IF today > certificate.expiryDate

    return EXPIRED

return VALID
```

---

# 10. API Specification

## 10.1 Issue Certificate

POST

```
/api/certificates
```

Role

ADMIN

Request

```json
{
  "userId": 1,
  "courseId": 2
}
```

---

## 10.2 Lookup Certificate

GET

```
/api/certificates/{certificateCode}
```

Role

Public

---

## 10.3 Revoke Certificate

PUT

```
/api/certificates/{id}/revoke
```

Role

ADMIN

Request

```json
{
  "reason":"Academic fraud"
}
```

---

# 11. Exception

| Exception | HTTP |
|------------|------|
| Certificate Not Found | 404 |
| Certificate Expired | 400 |
| Certificate Revoked | 400 |
| Access Denied | 403 |

---

# 12. Assumptions

- Một chứng chỉ chỉ được cấp một lần.
- Mỗi mã chứng chỉ là duy nhất.
- Chỉ Admin có quyền cấp hoặc thu hồi chứng chỉ.
- Public được phép tra cứu chứng chỉ.
- Hệ thống tự động tính thời hạn 01 năm kể từ ngày cấp.

---

# 13. Kết luận

Chức năng Certificate Management cho phép quản lý toàn bộ vòng đời của chứng chỉ từ lúc cấp, tra cứu đến thu hồi. Hệ thống đảm bảo kiểm tra trạng thái hợp lệ của chứng chỉ dựa trên thời hạn và trạng thái thu hồi, đồng thời phân quyền rõ ràng giữa người dùng và quản trị viên.