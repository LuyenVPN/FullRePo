package com.example.project.dto.payment;

import lombok.Data;

@Data
public class PaymentRequest {
    private Double amount;
    private String provider;
}
