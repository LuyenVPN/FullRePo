package com.example.miniprojectss13.auth;

import com.example.miniprojectss13.response.ApiResponse;
import com.example.miniprojectss13.security.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

// --- CONTROLLER ---
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        // Spring Security sẽ tự động hash password và so sánh với DB
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        // Nếu qua được bước trên nghĩa là đúng user/pass
        String token = jwtTokenProvider.generateToken(request.username());
        return ApiResponse.success(new TokenResponse(token));
    }
}
