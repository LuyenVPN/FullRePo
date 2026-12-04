package com.example.b2s9.controller;

import com.example.b2s9.model.Product;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping
public class HomeController {
    @GetMapping("/home")
    public String homePage(
            @CookieValue(value = "guest_name", required = false, defaultValue = "Khách lạ") String guestName,
            Model model
    ) {
        if ("Khách lạ".equals(guestName)) {
            model.addAttribute("msg", "Chào khách lạ!");
        } else {
            model.addAttribute("msg", "Chào mừng " + guestName + " trở lại!");
        }


        List<Product> products = List.of(
                new Product("Áo", 100000, "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTmUVECpE6UfnWiNvaxZoLnrF4Y-cVLZe9ArA&s"),
                new Product("Quần", 200000, "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTmUVECpE6UfnWiNvaxZoLnrF4Y-cVLZe9ArA&s"),
                new Product("Giày", 300000, "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTmUVECpE6UfnWiNvaxZoLnrF4Y-cVLZe9ArA&s")
        );

        model.addAttribute("products", products);

        return "home-page";
    }
}
