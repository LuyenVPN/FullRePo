package com.example.b3s18.service;

import com.example.b3s18.dto.CreateOrderRequest;
import com.example.b3s18.dto.OrderItemRequest;
import com.example.b3s18.entity.*;
import com.example.b3s18.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public Order createOrder(
            CreateOrderRequest request) {

        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow();

        Order order = new Order();
        order.setUser(user);
        order.setCreatedDate(LocalDateTime.now());
        order.setStatus("PENDING");

        List<OrderItem> items =
                new ArrayList<>();

        BigDecimal total =
                BigDecimal.ZERO;

        for (OrderItemRequest itemReq :
                request.getItems()) {

            Product product =
                    productRepository
                            .findById(itemReq.getProductId())
                            .orElseThrow(
                                    () -> new RuntimeException(
                                            "Không tìm thấy sản phẩm ID = "
                                                    + itemReq.getProductId()
                                    )
                            );

            OrderItem item =
                    new OrderItem();

            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(
                    itemReq.getQuantity()
            );

            item.setPriceBuy(
                    product.getPrice()
            );

            total = total.add(
                    product.getPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            itemReq.getQuantity()
                                    )
                            )
            );

            items.add(item);
        }

        order.setItems(items);
        order.setTotalMoney(total);

        return orderRepository.save(order);
    }

    public List<Order> myOrders() {

        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow();

        return orderRepository.findByUser(user);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order updateStatus(
            Long id,
            String status) {

        Order order =
                orderRepository
                        .findById(id)
                        .orElseThrow();

        order.setStatus(status);

        return orderRepository.save(order);
    }
}