package com.example.b3s19.controller;

import com.example.b3s19.dto.LogoutAllRequest;
import com.example.b3s19.dto.LogoutRequest;
import com.example.b3s19.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RefreshTokenService service;

    @PostMapping("/logout")
    public String logout(
            @RequestBody LogoutRequest request) {

        service.logout(
                request.getUserId(),
                request.getDeviceId()
        );

        return "Đăng xuất thiết bị hiện tại thành công";
    }

    @PostMapping("/logoutAllDevices")
    public String logoutAllDevices(
            @RequestBody LogoutAllRequest request) {

        service.logoutAllDevices(
                request.getUserId()
        );

        return "Đã đăng xuất tất cả thiết bị";
    }
}