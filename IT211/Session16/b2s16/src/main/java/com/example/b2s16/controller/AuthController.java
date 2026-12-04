package com.example.b2s16.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    @GetMapping("/api/v1/auth/login")
    public String login() {
        return "API Public hoạt động!";
    }
}