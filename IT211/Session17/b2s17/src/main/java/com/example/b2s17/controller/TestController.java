package com.example.b2s17.controller;

import com.example.b2s17.jwt.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserDetailsService userDetailsService;

    // PUBLIC: lấy token để test
    @GetMapping("/public/token")
    public String getToken() {
        return jwtTokenProvider.generateToken("testuser");
    }

    // PUBLIC
    @GetMapping("/public/hello")
    public String publicApi() {
        return "Public OK";
    }

    // PRIVATE (phải có JWT)
    @GetMapping("/private/hello")
    public String privateApi() {
        return "Private OK - JWT success";
    }
}