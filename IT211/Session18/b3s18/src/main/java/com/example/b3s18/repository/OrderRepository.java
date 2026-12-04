package com.example.b3s18.repository;

import com.example.b3s18.entity.Order;
import com.example.b3s18.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    List<Order> findByUser(User user);
}
