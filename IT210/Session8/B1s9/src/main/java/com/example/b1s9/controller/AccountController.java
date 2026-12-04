package com.example.b1s9.controller;

import com.example.b1s9.model.Account;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.support.SessionStatus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping
public class AccountController {
    List<Account> accounts =new ArrayList<>(
            Arrays.asList(
                    new Account(1L,"123","admin","Admin"),
                    new Account(2L,"123","user1","User 1"),
                    new Account(3L,"123","user2","User 2")
            )
    );

    @GetMapping
    public String index(){
        return "home";
    }
    @GetMapping("/login")
    public String viewLogin(Model model){
        model.addAttribute("dataLogin", new Account());
        return "login";
    }

    @PostMapping("/handle-login")
    public String handleLogin(
            @ModelAttribute(name ="dataLogin") Account account,
            Model model
    ){
        account.stream().anyMatch(a->a.getUsername().equals(account.getUsername()) && a.getPassword().equals(account.getPassword())
                ).findFirst()
                .orElse(null);
        if(account == null){
            model.addAttribute("error","Tài khoản hoặc mật khẩu không đúng");
            return "login";
        }else {
            System.out.println("Welcome "+account.getFullName());
        }
        return "home";
    }
    @GetMapping("/logout")
    public String logout(SessionStatus sessionStatus){
        sessionStatus.setComplete();
        return "home";
    }
}
