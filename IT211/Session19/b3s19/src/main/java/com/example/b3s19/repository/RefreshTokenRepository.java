package com.example.b3s19.repository;

import com.example.b3s19.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    void deleteByUserIdAndDeviceId(
            Long userId,
            String deviceId
    );

    void deleteByUserId(Long userId);

    void deleteByExpiryDateBefore(
            Instant now
    );
}
