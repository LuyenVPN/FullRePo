package com.example.b3s7.controller;

import com.example.b3s7.service.BankingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bank")
public class BankingController {

    @Autowired
    private BankingService bankingService;

    @GetMapping("/withdraw")
    public String withdraw(
            @RequestParam double amount,
            @RequestParam String otp
    ) {

        return bankingService.withdraw(amount, otp);
    }

    @GetMapping("/transfer")
    public String transfer(
            @RequestParam String toUser,
            @RequestParam double amount,
            @RequestParam String otp
    ) {

        return bankingService.transfer(toUser, amount, otp);
    }

    @GetMapping("/balance")
    public String balance() {

        return bankingService.getBalance();
    }
}