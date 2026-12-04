package com.example.project.service;

import com.example.project.dto.auth.RegisterRequest;

public interface AuthService {
    void register(RegisterRequest request);
}
