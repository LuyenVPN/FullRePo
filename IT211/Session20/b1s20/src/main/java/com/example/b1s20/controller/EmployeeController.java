package com.example.b1s20.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @GetMapping("/me")
    public Object me(Principal principal) {
        // returns username from security context
        return principal == null ? "anonymous" : principal.getName();
    }
}