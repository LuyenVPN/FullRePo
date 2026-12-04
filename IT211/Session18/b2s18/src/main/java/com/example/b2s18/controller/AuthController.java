package com.example.b2s18.controller;
import com.example.b2s18.dto.AuthResponse;
import com.example.b2s18.dto.LoginRequest;
import com.example.b2s18.dto.RegisterRequest;
import com.example.b2s18.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public String register(
            @RequestBody
            @Valid
            RegisterRequest request) {

        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request) {

        return authService.login(request);
    }
}