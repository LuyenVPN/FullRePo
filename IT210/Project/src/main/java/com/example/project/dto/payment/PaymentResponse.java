package com.example.project.dto.payment;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PaymentResponse {

    private String transactionCode;

    private String paymentUrl;

    private String status;
}
