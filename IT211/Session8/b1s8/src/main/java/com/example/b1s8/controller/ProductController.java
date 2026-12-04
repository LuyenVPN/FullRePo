package com.example.b1s8.controller;

import com.example.b1s8.model.dto.StockRequest;
import com.example.b1s8.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/stock-in")
    public String stockIn(
            @Valid @RequestBody StockRequest request,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role
    ) {

        productService.stockIn(
                request.getSku(),
                request.getQuantity(),
                username,
                role
        );

        return "Nhập kho thành công";
    }

    @PostMapping("/stock-out")
    public String stockOut(
            @Valid @RequestBody StockRequest request,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role
    ) {

        productService.stockOut(
                request.getSku(),
                request.getQuantity(),
                username,
                role
        );

        return "Xuất kho thành công";
    }

    @GetMapping("/inspect")
    public Map<String, Object> inspectInventory(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role
    ) {

        return productService.inspectInventory(
                username,
                role
        );
    }

    @DeleteMapping("/{id}")
    public String deleteProduct(
            @PathVariable Long id,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role
    ) {

        productService.deleteProduct(
                id,
                username,
                role
        );

        return "Xóa sản phẩm thành công";
    }
}
