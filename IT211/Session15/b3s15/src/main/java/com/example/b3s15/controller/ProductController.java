package com.example.b3s15.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
public class ProductController {

    @GetMapping("/products")
    public List<String> getAllProducts() {

        return Arrays.asList(
                "Laptop Thinkpad",
                "Chuột Logitech",
                "Bàn phím Akko"
        );
    }

    @GetMapping("/")
    public String home() {
        return "Chào mừng đến với SmartRetail Hub";
    }
}