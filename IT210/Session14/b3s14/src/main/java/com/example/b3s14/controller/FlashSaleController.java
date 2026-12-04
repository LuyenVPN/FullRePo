package com.example.b3s14.controller;


import com.example.b3s14.service.FlashSaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
public class FlashSaleController {

    @Autowired
    private FlashSaleService service;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("productId", 1);
        return "index";
    }

    @PostMapping("/buy")
    public String buy(@RequestParam Long productId,
                      @RequestParam int quantity,
                      Model model) {

        String result = service.buyProduct(productId, quantity);
        model.addAttribute("message", result);

        return "result";
    }

    @PostMapping("/multi-buy")
    public String multiBuy(Model model) {
        List<String> results = Collections.synchronizedList(new ArrayList<>());
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Thread t = new Thread(() -> {
                String result = service.buyProduct(1L, 1);
                results.add(result);
            });
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException ignored) {
            }
        }
        model.addAttribute("results", results);
        return "result";
    }
}