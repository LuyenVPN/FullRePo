package com.example.b3s8.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RefundRequest {

    @NotBlank(message = "Transaction code cannot be blank")
    @Pattern(
            regexp = "^[A-Z0-9]+$",
            message = "Invalid transaction code format"
    )
    private String transactionCode;

    @NotNull
    private Double amount;
}