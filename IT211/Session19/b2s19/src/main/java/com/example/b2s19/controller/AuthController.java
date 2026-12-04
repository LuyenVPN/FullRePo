package com.example.b2s19.controller;

import com.example.b2s19.service.SecureTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SecureTokenService tokenService;

    @PostMapping("/token")
    public String generateToken(
            @RequestParam String username) {

        return tokenService.generateAccessToken(username);
    }

    @PostMapping("/validate")
    public boolean validateToken(
            @RequestBody String token) {

        return tokenService.validateToken(token);
    }
}
