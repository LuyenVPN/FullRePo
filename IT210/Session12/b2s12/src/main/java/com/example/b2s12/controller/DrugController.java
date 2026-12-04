package com.example.b2s12.controller;

import com.example.b2s12.model.Drug;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/drugs")
public class DrugController {
    @GetMapping
    public String test() {
        return "hello";
    }
    @PostMapping
    public String createDrug(@Valid @RequestBody Drug drug) {
        return "hello";
    }
}
