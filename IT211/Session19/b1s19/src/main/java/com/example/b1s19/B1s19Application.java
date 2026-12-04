package com.example.b1s19;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@SpringBootApplication
public class B1s19Application {

    public static void main(String[] args) {
        SpringApplication.run(B1s19Application.class, args);

        TokenService tokenService = new TokenService();

        String token =
                tokenService.generateAccessToken("admin");

        System.out.println("Token:");
        System.out.println(token);

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(tokenService.getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        Date issuedAt = claims.getIssuedAt();
        Date expiration = claims.getExpiration();

        long diff =
                expiration.getTime() - issuedAt.getTime();

        System.out.println("\nIssued At : " + issuedAt);
        System.out.println("Expires At: " + expiration);

        System.out.println(
                "Expiration Time (minutes): "
                        + TimeUnit.MILLISECONDS.toMinutes(diff)
        );

        System.out.println(
                "Token Valid: "
                        + tokenService.validateToken(token)
        );
    }

}
