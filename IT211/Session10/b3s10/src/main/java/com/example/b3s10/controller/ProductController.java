package com.example.b3s10.controller;

import com.example.b3s10.dto.ProductRequest;
import com.example.b3s10.entity.Product;
import com.example.b3s10.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final InventoryService inventoryService;

    @PostMapping
    public Product create(@RequestBody ProductRequest request) {
        return inventoryService.createProduct(request);
    }
}
