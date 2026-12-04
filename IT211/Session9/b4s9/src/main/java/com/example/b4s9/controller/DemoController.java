package com.example.b4s9.controller;

import com.example.b4s9.service.DemoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/log")
public class DemoController {

    @Autowired
    private DemoService demoService;

    @GetMapping("/test")
    public String testLog(
            @RequestParam(required = false) String type
    ) {

        return demoService.testLog(type);
    }
}
