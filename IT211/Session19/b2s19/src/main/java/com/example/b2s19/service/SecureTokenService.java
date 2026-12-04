package com.example.b2s19.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class SecureTokenService {

    private static final long ACCESS_TOKEN_EXPIRATION_MINUTES = 15;

    private SecretKey getSigningKey() {

        String secret = System.getenv("JWT_SECRET_KEY");

        if (secret == null || secret.length() < 32) {

            System.out.println(
                    "[CẢNH BÁO] Không tìm thấy JWT_SECRET_KEY hoặc khóa quá ngắn."
            );

            System.out.println(
                    "[CẢNH BÁO] Đang sử dụng khóa mặc định để phục vụ demo."
            );

            secret =
                    "ThisIsAVeryStrongSecretKeyForJWT123456789";
        }

        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateAccessToken(String username) {

        Instant now = Instant.now();

        Instant expiry =
                now.plus(
                        ACCESS_TOKEN_EXPIRATION_MINUTES,
                        ChronoUnit.MINUTES
                );

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {

        try {

            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);

            System.out.println(
                    "[THÀNH CÔNG] Token hợp lệ."
            );

            return true;

        } catch (Exception e) {

            System.out.println(
                    "[BẢO MẬT] Phát hiện token không hợp lệ: "
                            + e.getMessage()
            );

            return false;
        }
    }

    public SecretKey getKey() {
        return getSigningKey();
    }
}