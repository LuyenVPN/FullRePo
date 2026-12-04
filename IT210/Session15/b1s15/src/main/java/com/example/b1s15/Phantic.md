# Bài tập: Lọc Sản Phẩm Theo Giá

## Phần 1: Phân tích logic sai

### Lỗi 1: Sai toán tử so sánh giá
- Method hiện tại dùng: `LessThan` ( < )
- Yêu cầu nghiệp vụ: giá phải **≤ maxPrice**
- Hậu quả: sản phẩm có giá đúng bằng maxPrice bị loại

Ví dụ:
- iPhone 13 | Điện thoại | 10,000,000 | stock = 5
- Samsung A50 | Điện thoại | 9,000,000 | stock = 10

Input:
- category = "Điện thoại"
- maxPrice = 10,000,000

Kết quả sai:
- Chỉ trả về Samsung A50
- Thiếu iPhone 13

---

### Lỗi 2: Thiếu điều kiện tồn kho
- Method không kiểm tra `stockQuantity > 0`
- Vi phạm yêu cầu: chỉ lấy sản phẩm còn hàng

Ví dụ:
- Nokia C1 | Điện thoại | 8,000,000 | stock = 0
- Samsung A50 | Điện thoại | 9,000,000 | stock = 10

Kết quả sai:
- Trả về cả Nokia C1 (hết hàng)

---

## Phần 2: Cách sửa đúng

### Method đúng chuẩn
```java
List<Product> findByCategoryAndPriceLessThanEqualAndStockQuantityGreaterThan(
    String category, Double maxPrice, Integer stockQuantity
);

- Ý nghĩa:
- LessThanEqual: đảm bảo giá ≤ maxPrice
- GreaterThan: đảm bảo stockQuantity > 0