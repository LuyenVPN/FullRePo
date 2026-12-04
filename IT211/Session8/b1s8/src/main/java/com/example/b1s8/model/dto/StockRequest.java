package com.example.b1s8.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class StockRequest {

    @NotBlank(message = "sku không được để trống")
    private String sku;

    @Positive(message = "quantity phải > 0")
    private Integer quantity;
}
