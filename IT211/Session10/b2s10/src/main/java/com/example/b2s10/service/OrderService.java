package com.example.b2s10.service;


import com.example.b2s10.model.dto.CreateOrderRequest;
import com.example.b2s10.model.entity.Order;
import com.example.b2s10.model.entity.User;
import com.example.b2s10.repository.OrderRepository;
import com.example.b2s10.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public Order createOrder(CreateOrderRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {

                    log.warn(
                            "Không tìm thấy user id={}",
                            request.getUserId()
                    );

                    return new RuntimeException("User không tồn tại");
                });

        Order order = Order.builder()
                .user(user)
                .totalAmount(request.getTotalAmount())
                .status("PENDING")
                .build();

        log.info(
                "Tạo order thành công orderAmount={}, userId={}",
                request.getTotalAmount(),
                user.getId()
        );

        return orderRepository.save(order);
    }
}
