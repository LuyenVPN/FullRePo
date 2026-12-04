package com.example.b1s15.controller;


import com.example.b1s15.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.findAll());
        return "index";
    }

    @GetMapping("/filter")
    public String filter(
            @RequestParam String category,
            @RequestParam Double maxPrice,
            Model model
    ) {
        model.addAttribute("products",
                productService.filter(category, maxPrice));
        return "index";
    }
}