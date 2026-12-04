package com.example.b3s8.controller;

import com.example.b3s8.model.dto.PaymentRequest;
import com.example.b3s8.model.dto.RefundRequest;
import com.example.b3s8.model.entity.Transaction;
import com.example.b3s8.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/domestic")
    public Transaction domesticPayment(
            @Valid @RequestBody PaymentRequest request
    ) {

        return paymentService.processDomesticPayment(request);
    }

    @PostMapping("/international")
    public Transaction internationalPayment(
            @Valid @RequestBody PaymentRequest request
    ) {

        return paymentService.processInternationalPayment(request);
    }

    @PostMapping("/refund")
    public Transaction refund(
            @Valid @RequestBody RefundRequest request
    ) {

        return paymentService.processRefund(request);
    }
}
