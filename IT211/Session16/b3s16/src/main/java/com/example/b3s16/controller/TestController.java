package com.example.b3s16.controller;

import com.example.b3s16.entity.User;
import com.example.b3s16.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/{username}")
    public User findUser(@PathVariable String username) {
        return userRepository.findByUsername(username)
                .orElse(null);
    }
}
