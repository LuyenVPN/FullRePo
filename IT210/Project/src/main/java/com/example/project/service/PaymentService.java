package com.example.project.service;

import com.example.project.dto.payment.PaymentRequest;

public interface PaymentService {
    void createPayment(Integer appointmentId, PaymentRequest request);
    void handleCallback(String status, String transactionCode);
}
