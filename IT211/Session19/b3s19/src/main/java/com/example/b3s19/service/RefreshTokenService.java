package com.example.b3s19.service;

import com.example.b3s19.entity.RefreshToken;
import com.example.b3s19.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository repository;

    public RefreshToken createRefreshToken(
            Long userId,
            String deviceId) {

        if (deviceId == null || deviceId.isBlank()) {
            deviceId = UUID.randomUUID().toString();
        }

        RefreshToken token = new RefreshToken();

        token.setUserId(userId);

        token.setToken(
                UUID.randomUUID().toString());

        token.setDeviceId(deviceId);

        token.setExpiryDate(
                Instant.now()
                        .plus(7, ChronoUnit.DAYS));

        return repository.save(token);
    }

    @Transactional
    public void logout(
            Long userId,
            String deviceId) {

        repository.deleteByUserIdAndDeviceId(
                userId,
                deviceId
        );
    }

    @Transactional
    public void logoutAllDevices(
            Long userId) {

        repository.deleteByUserId(userId);
    }

    public void cleanupExpiredTokens() {

        repository.deleteByExpiryDateBefore(
                Instant.now()
        );

        System.out.println(
                "Đã dọn dẹp Refresh Token hết hạn");
    }
}
