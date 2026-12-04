package com.example.b1s20.service;

import com.example.b1s20.entity.Employee;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class JwtService {

    private static final String SECRET =
            "abcdefghijklmnopqrstuvwxyzabcdefghijklmnopqrstuvwxyz"; // make it at least 256-bit

    private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());

    public String generateAccessToken(Employee employee) {

        var roles = employee.getRoles()
                .stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toList());

        Map<String, Object> claims = Map.of("roles", roles);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(employee.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 15 * 60 * 1000)) // 15 minutes
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(Employee employee) {
        return Jwts.builder()
                .setSubject(employee.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000)) // 7 days
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        try {
            Claims body = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return body.getSubject();
        } catch (JwtException e) {
            return null;
        }
    }

    public boolean isValid(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}