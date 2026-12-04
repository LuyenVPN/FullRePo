package com.example.b3s17.service;

import com.example.b3s17.dto.LoginRequest;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final JwtService jwtService;

    public AuthService(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    public String login(LoginRequest request) {

        if ("dev1".equals(request.getUsername())
                && "123456".equals(request.getPassword())) {

            return jwtService.generateToken(request.getUsername());
        }

        throw new RuntimeException("Invalid credentials");
    }
}
