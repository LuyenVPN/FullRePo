package com.example.project.repository;

import com.example.project.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    Optional<Payment> findByTransactionCode(String transactionCode);

    Optional<Payment> findByAppointmentId(Integer appointmentId);
}
