package com.example.b3s5.controller;

import com.example.b3s5.entity.Product;
import com.example.b3s5.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    // Lấy danh sách sản phẩm
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Lấy sản phẩm theo id
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(
            @PathVariable Long id
    ) {

        Product product = productRepository.findById(id)
                .orElse(null);

        if (product == null) {
            return ResponseEntity
                    .status(404)
                    .body("Không tìm thấy sản phẩm với id = " + id);
        }

        return ResponseEntity.ok(product);
    }

    // Thêm sản phẩm mới
    @PostMapping
    public ResponseEntity<?> createProduct(
            @Valid @RequestBody Product product
    ) {

        Product savedProduct = productRepository.save(product);

        return ResponseEntity
                .status(201)
                .body(savedProduct);
    }
}
