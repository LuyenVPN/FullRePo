package com.example.b1s20.controller;

import com.example.b1s20.dto.AuthResponse;
import com.example.b1s20.dto.LoginRequest;
import com.example.b1s20.dto.RefreshRequest;
import com.example.b1s20.security.EmployeeDetails;
import com.example.b1s20.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService svc) {
        this.authService = svc;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest req) {
        return ResponseEntity.ok(authService.refresh(req));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.badRequest().body("Not authenticated");
        }
        var principal = authentication.getPrincipal();
        if (principal instanceof EmployeeDetails details) {
            authService.logout(details.getId());
            // clear security context
            org.springframework.security.core.context.SecurityContextHolder.clearContext();
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }
}