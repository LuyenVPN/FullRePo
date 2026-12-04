package com.example.b2s15.controller;

import com.example.b2s15.model.Order;
import com.example.b2s15.repository.OrderRepository;
import com.example.b2s15.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    @GetMapping
    public String view(Model model) {
        List<Order> orders = orderRepository.findAll();
        model.addAttribute("orders", orders);
        return "index";
    }

    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return "redirect:/orders";
    }
}