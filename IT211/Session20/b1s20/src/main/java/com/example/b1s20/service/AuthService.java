package com.example.b1s20.service;

import com.example.b1s20.dto.AuthResponse;
import com.example.b1s20.dto.LoginRequest;
import com.example.b1s20.dto.RefreshRequest;
import com.example.b1s20.entity.Employee;
import com.example.b1s20.entity.Token;
import com.example.b1s20.entity.TokenType;
import com.example.b1s20.repository.EmployeeRepository;
import com.example.b1s20.repository.TokenRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager,
                       EmployeeRepository employeeRepository,
                       TokenRepository tokenRepository,
                       JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.employeeRepository = employeeRepository;
        this.tokenRepository = tokenRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Employee employee = employeeRepository
                .findByUsername(request.getUsername())
                .orElseThrow();

        String accessToken = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);

        tokenRepository.save(
                Token.builder()
                        .tokenValue(accessToken)
                        .tokenType(TokenType.ACCESS)
                        .revoked(false)
                        .expired(false)
                        .employee(employee)
                        .build()
        );

        tokenRepository.save(
                Token.builder()
                        .tokenValue(refreshToken)
                        .tokenType(TokenType.REFRESH)
                        .revoked(false)
                        .expired(false)
                        .employee(employee)
                        .build()
        );

        return new AuthResponse(
                accessToken,
                refreshToken
        );
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtService.isValid(refreshToken)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        var tokenEntity = tokenRepository.findByTokenValue(refreshToken)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token not found"));

        if (tokenEntity.isRevoked() || tokenEntity.isExpired() || tokenEntity.getTokenType() != TokenType.REFRESH) {
            throw new IllegalArgumentException("Refresh token is not valid");
        }

        Employee employee = tokenEntity.getEmployee();

        String newAccessToken = jwtService.generateAccessToken(employee);

        tokenRepository.save(
                Token.builder()
                        .tokenValue(newAccessToken)
                        .tokenType(TokenType.ACCESS)
                        .revoked(false)
                        .expired(false)
                        .employee(employee)
                        .build()
        );

        return new AuthResponse(newAccessToken, refreshToken);
    }

    @Transactional
    public void logout(Long employeeId) {
        List<Token> tokens = tokenRepository.findByEmployeeIdAndRevokedFalseAndExpiredFalse(employeeId);

        // Use Stream API to update flags
        tokens.stream()
                .peek(t -> { t.setRevoked(true); t.setExpired(true); })
                .forEach(t -> {}); // peek used + terminal op

        tokenRepository.saveAll(tokens);
    }
}