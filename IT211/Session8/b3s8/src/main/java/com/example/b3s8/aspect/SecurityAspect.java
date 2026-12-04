package com.example.b3s8.aspect;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class SecurityAspect {

    private final HttpServletRequest request;

    /*
        =========================
        OTP SECURITY
        =========================
     */

    @Before("@annotation(com.example.payment.annotation.RequireOtp)")
    public void validateOtp(JoinPoint joinPoint) {

        String otp = request.getHeader("X-OTP");

        if (otp == null || !otp.equals("123456")) {
            throw new RuntimeException("Invalid OTP");
        }
    }

    /*
        =========================
        MANAGER SECURITY
        =========================
     */

    @Before("@annotation(com.example.payment.annotation.RequireManagerApproval)")
    public void validateManagerRole(JoinPoint joinPoint) {

        String role = request.getHeader("X-Role");

        if (role == null || !role.equals("MANAGER")) {
            throw new RuntimeException("Access denied. Manager role required");
        }
    }
}
