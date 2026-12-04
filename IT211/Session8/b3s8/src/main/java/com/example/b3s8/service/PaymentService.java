package com.example.b3s8.service;

import com.example.b3s8.annotation.RequireManagerApproval;
import com.example.b3s8.annotation.RequireOtp;
import com.example.b3s8.model.dto.PaymentRequest;
import com.example.b3s8.model.dto.RefundRequest;
import com.example.b3s8.model.entity.Transaction;
import com.example.b3s8.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final TransactionRepository transactionRepository;

    public Transaction processDomesticPayment(PaymentRequest request) {

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .type("DOMESTIC")
                .build();

        return transactionRepository.save(transaction);
    }

    @RequireOtp
    public Transaction processInternationalPayment(PaymentRequest request) {

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .type("INTERNATIONAL")
                .build();

        return transactionRepository.save(transaction);
    }

    @RequireManagerApproval
    public Transaction processRefund(RefundRequest request) {

        Transaction transaction = Transaction.builder()
                .transactionCode(request.getTransactionCode())
                .amount(request.getAmount())
                .type("REFUND")
                .build();

        return transactionRepository.save(transaction);
    }
}