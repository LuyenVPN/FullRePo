package com.example.b4s16.controller;

import com.example.b4s16.security.UserDetailServiceCustom;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
public class TestController {

    private final UserDetailServiceCustom service;

    public TestController(UserDetailServiceCustom service) {
        this.service = service;
    }

    @GetMapping("/{username}")
    public UserDetails getUser(
            @PathVariable String username
    ) {
        return service.loadUserByUsername(username);
    }
}
