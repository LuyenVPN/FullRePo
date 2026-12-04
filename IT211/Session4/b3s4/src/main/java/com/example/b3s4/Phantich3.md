# [Vận dụng cơ bản 3] Tìm Phim Theo Thể Loại — @RequestParam hay @PathVariable?

---

# 1. Bối cảnh & Nghiệp vụ

Ứng dụng streaming phim cần hỗ trợ hai chức năng:

1. Xem chi tiết phim theo ID
2. Lọc danh sách phim theo thể loại

Cần thiết kế REST API đúng chuẩn cho từng trường hợp.

---

# 2. Hai tình huống cần xử lý

## Tình huống A — Xem chi tiết phim

Client gửi:

```http
GET /api/v1/movies/M001
```

Mục tiêu:

- Lấy đúng phim có `movieId = M001`

---

## Tình huống B — Lọc theo thể loại

Client gửi:

```http
GET /api/v1/movies?genre=Sci-Fi
```

Mục tiêu:

- Lấy danh sách phim thuộc thể loại `Sci-Fi`

---

# PHẦN 1 – LÝ THUYẾT

# 1. So sánh @PathVariable và @RequestParam

| Tiêu chí | @PathVariable | @RequestParam |
|---|---|---|
| Vị trí | Trong URL path | Sau dấu `?` |
| Mục đích | Định danh tài nguyên cụ thể | Lọc, tìm kiếm, phân trang |
| Bắt buộc | Thường bắt buộc | Có thể optional |
| RESTful | Rất RESTful | Dùng cho filter/query |
| Ví dụ | `/movies/M001` | `/movies?genre=Sci-Fi` |

---

# 2. @PathVariable là gì?

`@PathVariable` dùng để lấy giá trị nằm trực tiếp trong URL path.

Ví dụ:

```http
GET /api/v1/movies/M001
```

Trong đó:

```text
M001
```

là định danh của một tài nguyên cụ thể.

Controller:

```java
@GetMapping("/{movieId}")
public Movie getMovieById(@PathVariable String movieId)
```

---

# 3. @RequestParam là gì?

`@RequestParam` dùng để lấy dữ liệu query parameter.

Ví dụ:

```http
GET /api/v1/movies?genre=Sci-Fi
```

Trong đó:

```text
genre=Sci-Fi
```

là điều kiện lọc dữ liệu.

Controller:

```java
@GetMapping
public List<Movie> getMoviesByGenre(@RequestParam String genre)
```

---

# 4. Vì sao không thể hoán đổi cho nhau?

## Sai nếu dùng PathVariable cho filter

Ví dụ:

```http
GET /api/v1/movies/Sci-Fi
```

Server sẽ hiểu:

```text
Sci-Fi là movieId
```

không phải genre.

---

## Sai nếu dùng RequestParam cho ID tài nguyên

Ví dụ:

```http
GET /api/v1/movies?id=M001
```

Vẫn hoạt động nhưng không RESTful bằng:

```http
GET /api/v1/movies/M001
```

Vì ID tài nguyên nên nằm trong path.

---

# 5. Thiết kế RESTful chuẩn hơn

## Lấy chi tiết tài nguyên

```http
GET /api/v1/movies/M001
```

→ dùng `@PathVariable`

---

## Lọc/tìm kiếm

```http
GET /api/v1/movies?genre=Sci-Fi
```

→ dùng `@RequestParam`

---

# Kết luận lý thuyết

| Trường hợp | Annotation đúng |
|---|---|
| Định danh tài nguyên | @PathVariable |
| Filter / Search | @RequestParam |

---