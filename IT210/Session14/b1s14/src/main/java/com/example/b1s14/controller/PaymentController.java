package com.example.b1s14.controller;


import com.example.b1s14.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/pay")
    public String pay(@RequestParam Long orderId,
                      @RequestParam Long walletId,
                      @RequestParam double amount,
                      Model model) {
        try {
            paymentService.processPayment(orderId, walletId, amount);
            model.addAttribute("message", "Thanh toán thành công");
        } catch (Exception e) {
            model.addAttribute("message", "Thanh toán thất bại: " + e.getMessage());
        }
        return "result";
    }
}