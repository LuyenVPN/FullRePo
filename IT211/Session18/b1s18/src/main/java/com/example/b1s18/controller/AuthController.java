package com.example.b1s18.controller;
import com.example.b1s18.dto.AuthResponse;
import com.example.b1s18.dto.LoginRequest;
import com.example.b1s18.dto.RegisterRequest;
import com.example.b1s18.service.AuthService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public String register(
            @RequestBody RegisterRequest request) {

        authService.register(request);

        return "Register success";
    }

    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request) {

        return authService.login(request);
    }
}