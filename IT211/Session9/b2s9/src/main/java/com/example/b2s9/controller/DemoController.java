package com.example.b2s9.controller;

import com.example.b2s9.service.DemoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/discount")
public class DemoController {

    @Autowired
    private DemoService demoService;

    @PostMapping("/apply")
    public String applyDiscount(
            @RequestParam String userId,
            @RequestParam String code
    ) {

        return demoService.applyDiscount(userId, code);
    }
}
