package com.example.b2s10.controller;


import com.example.b2s10.model.dto.CreateAccountRequest;
import com.example.b2s10.model.entity.UserAccount;
import com.example.b2s10.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public UserAccount createAccount(
            @Valid @RequestBody CreateAccountRequest request
    ) {
        return accountService.createAccount(request);
    }
}