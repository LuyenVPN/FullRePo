# Vận dụng cơ bản: Kiểm thử chức năng tính toán phí vận chuyển

## 1. Bối cảnh

Bạn là lập trình viên backend tại một công ty logistic. Hệ thống hiện đang triển khai API tính phí vận chuyển dựa trên:

- Cân nặng gói hàng
- Khoảng cách giao hàng

Tuy nhiên, khách hàng phản ánh rằng hệ thống đang tính sai phí trong một số trường hợp như:

- Cân nặng số lẻ: `1.5kg`, `2.3kg`
- Khoảng cách ở ngưỡng biên: `49km`, `50km`

---

# 2. Quy tắc nghiệp vụ

| Điều kiện | Phí |
|---|---|
| 1kg đầu tiên | 50.000 VND |
| Mỗi kg tiếp theo hoặc phân số của kg | +10.000 VND |
| Khoảng cách dưới 10km | Không tính thêm |
| Khoảng cách từ 10km đến dưới 50km | +5.000 VND/km |
| Khoảng cách từ 50km trở lên | +4.000 VND/km |


# 3. Phân tích lỗi logic

## 3.1 Lỗi tính phí cân nặng số lẻ

### Đoạn code gây lỗi

```java
Math.floor(weightKg - 1)
```

### Vấn đề

`Math.floor()` sẽ làm tròn xuống.

Ví dụ:

```java
weightKg = 1.5

weightKg - 1 = 0.5

Math.floor(0.5) = 0
```

Hệ thống sẽ tính:

```java
50000 + 0 * 10000 = 50000
```

Trong khi theo nghiệp vụ:

- Chỉ cần vượt quá 1kg dù là 0.1kg vẫn phải tính thêm 10.000 VND.

Kết quả đúng phải là:

```java
60000
```

---

## Nguyên nhân

Hệ thống:
- bỏ qua phần cân nặng lẻ
- làm tròn xuống thay vì làm tròn lên

---

## Cách sửa

Sử dụng:

```java
Math.ceil()
```

Ví dụ:

```java
Math.ceil(1.5 - 1)
= Math.ceil(0.5)
= 1
```

→ tính thêm đúng 1 mức phí.

---

# 3.2 Lỗi tính phí khoảng cách ở ngưỡng biên

## Đoạn code gây lỗi

```java
if (distanceKm < 50) {
    distanceFee = distanceKm * 5000;
} else {
    distanceFee = distanceKm * 4000;
}
```

---

## Trường hợp 49km

```java
49 * 5000 = 245000
```

---

## Trường hợp 50km

```java
50 * 4000 = 200000
```

---

## Vấn đề

Khoảng cách lớn hơn lại có phí thấp hơn:

| Khoảng cách | Phí |
|---|---|
| 49km | 245.000 |
| 50km | 200.000 |

Điều này không hợp lý.

---

## Nguyên nhân

Hệ thống đang:
- chuyển toàn bộ cách tính sang `4.000/km`
- thay vì chỉ giảm giá cho phần vượt quá 50km

---

## Logic đúng

### Với 50km

- 40km đầu tiên:

```java
40 * 5000 = 200000
```

- chưa có phần vượt

Tổng:

```java
200000
```

---

### Với 60km

- 40km đầu:

```java
40 * 5000 = 200000
```

- 10km vượt:

```java
10 * 4000 = 40000
```

Tổng:

```java
240000
```

---


# 4. Kết luận

## Các lỗi chính

| Lỗi | Nguyên nhân |
|---|---|
| Sai phí cân nặng số lẻ | Dùng `Math.floor()` |
| Sai phí ở mốc 50km | Tính toàn bộ quãng đường theo 4.000/km |

---

## Sau khi sửa

Hệ thống:

- tính đúng cho cân nặng số lẻ
- xử lý đúng các giá trị biên
- vượt qua toàn bộ test cases
- đảm bảo đúng quy tắc nghiệp vụ
- ổn định hơn khi triển khai thực tế
