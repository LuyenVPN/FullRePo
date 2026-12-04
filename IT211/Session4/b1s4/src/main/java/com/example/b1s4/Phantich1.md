# PHẦN 1 – PHÂN TÍCH LOGIC

## 1. Hiện tượng lỗi

API trả về:

```text
[Movie@3a1b2c3d, Movie@4f2e1a0b]
```

thay vì:

```json
[
  {
    "movieId": "M001",
    "title": "Inception"
  }
]
```

Do đó frontend không thể parse dữ liệu JSON.

---

## 2. Nguyên nhân lỗi

Lỗi nằm ở dòng:

```java
//return movies.toString();
```

`movies` là:

```java
//List<Movie>
```

Khi gọi:

```java
//movies.toString()
```

Java sẽ:

1. Gọi `toString()` của `List`
2. `List` tiếp tục gọi `toString()` của từng object `Movie`

Tuy nhiên class `Movie` không override phương thức `toString()`.

Do đó Java dùng `toString()` mặc định từ class `Object`.

Format mặc định:

```text
TênClass@địa_chỉ_bộ_nhớ
```

Ví dụ:

```text
Movie@3a1b2c3d
```

Nên kết quả cuối cùng là:

```text
[Movie@3a1b2c3d, Movie@4f2e1a0b]
```

---

## 3. Vì sao đây không phải JSON?

JSON hợp lệ cần có:

- Dấu `{ }`
- Key/value
- Dấu `:`
- Chuỗi đặt trong dấu `" "`

Ví dụ JSON đúng:

```json
[
  {
    "movieId": "M001",
    "title": "Inception",
    "genre": "Sci-Fi",
    "rating": 8.8
  }
]
```

Trong khi dữ liệu hiện tại chỉ là text thông thường.

Frontend không thể convert thành object JavaScript.

---

## 4. Gốc rễ vấn đề

Sai tư duy ở chỗ:

```java
//return movies.toString();
```

Trong Spring Boot REST API:

- Không cần tự chuyển object thành String
- Chỉ cần trả về object hoặc `List` object
- Spring Boot sẽ tự serialize sang JSON bằng Jackson

---

## 5. Hướng xử lý đúng

Cần sửa:

```java
public String getMovies();
```

thành:

```java
public List<Movie> getMovies();
```

và:

```java
//return movies;
```

Spring Boot sẽ tự động trả JSON hợp lệ.