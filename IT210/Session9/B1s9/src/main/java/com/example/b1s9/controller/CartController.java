package com.example.b1s9.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping
public class CartController {

    @PostMapping("/add-to-cart")
    public String addToCart(@RequestParam("productId") String productId,
                            HttpSession session) {

        List<String> cart = (List<String>) session.getAttribute("myCart");
        if (cart == null) {
            cart = new ArrayList<>();
        }

        cart.add(productId);
        session.setAttribute("myCart", cart);

        return "redirect:/checkout";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {

        List<String> cart = (List<String>) session.getAttribute("myCart");
        model.addAttribute("cart", cart);

        if (cart == null || cart.isEmpty()) {
            model.addAttribute("message", "Giỏ hàng trống");
        } else {
            model.addAttribute("message", "Có " + cart.size() + " sản phẩm");
        }

        return "checkout-page";
    }

    @PostMapping("/checkout")
    public String processCheckout(HttpSession session, Model model) {

        List<String> cart = (List<String>) session.getAttribute("myCart");

        if (cart == null || cart.isEmpty()) {
            model.addAttribute("message", "Không có gì để thanh toán");
            return "checkout-page";
        }

        session.removeAttribute("myCart");

        model.addAttribute("message", "Thanh toán thành công!");
        return "checkout-page";
    }
}


//Nguyên nhân gốc: dùng sai scope (HttpServletRequest)
//Redirect là tác nhân làm lộ lỗi vì tạo request mới