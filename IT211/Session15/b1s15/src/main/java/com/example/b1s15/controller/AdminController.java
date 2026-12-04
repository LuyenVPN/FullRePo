package com.example.b1s15.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {

    @GetMapping("/")
    public String home() {
        return "Chào mừng đến với hệ thống SmartRetail Hub";
    }

    @GetMapping("/public/products")
    public String getPublicProducts() {
        return "Danh sách sản phẩm công khai";
    }

    @GetMapping("/admin/orders")
    public String getOrders() {
        return "Danh sách tất cả đơn hàng (Chỉ quản trị viên được xem)";
    }

    @GetMapping("/user/profile")
    public String userProfile() {
        return "Thông tin hồ sơ người dùng";
    }
}
