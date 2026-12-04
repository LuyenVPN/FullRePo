package com.example.project.controller;

import com.example.project.dto.auth.RegisterRequest;
import com.example.project.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model
    ) {
        if (error != null) {
            model.addAttribute("errorMessage", "Tên đăng nhập hoặc mật khẩu không đúng");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "Bạn đã đăng xuất thành công");
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        RegisterRequest request = new RegisterRequest();
        request.setRole(com.example.project.enums.Role.PATIENT);
        model.addAttribute("registerRequest", request);
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            authService.register(request);
        } catch (RuntimeException ex) {
            model.addAttribute("registerError", ex.getMessage());
            return "auth/register";
        }

        return "redirect:/login?registered";
    }
}
