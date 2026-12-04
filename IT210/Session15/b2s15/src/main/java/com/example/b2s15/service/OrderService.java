package com.example.b2s15.service;

import com.example.b2s15.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    public String cancelOrder(Long orderId) {

        if (orderId == null || orderId <= 0) {
            return "Invalid orderId";
        }

        int result = orderRepository.cancelFraudulentOrder(orderId);

        if (result == 0) {
            return "Order not found OR already delivered";
        }

        return "Cancel success";
    }
}