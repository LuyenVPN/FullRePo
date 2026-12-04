package com.example.b1s8.service;

import com.example.b1s8.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public void stockIn(
            String sku,
            Integer quantity,
            String username,
            String role
    ) {

        int updated = productRepository.stockIn(sku, quantity);

        if (updated == 0) {
            throw new RuntimeException("Không tìm thấy sản phẩm");
        }
    }

    public void stockOut(
            String sku,
            Integer quantity,
            String username,
            String role
    ) {

        int updated = productRepository.stockOut(sku, quantity);

        if (updated == 0) {
            throw new RuntimeException("Không đủ hàng hoặc không tồn tại sản phẩm");
        }
    }

    public Map<String, Object> inspectInventory(
            String username,
            String role
    ) {

        Long totalQuantity = productRepository.totalQuantity();
        Double totalValue = productRepository.totalInventoryValue();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalQuantity", totalQuantity);
        result.put("totalValue", totalValue);

        return result;
    }

    public void deleteProduct(
            Long id,
            String username,
            String role
    ) {
        productRepository.deleteById(id);
    }
}
