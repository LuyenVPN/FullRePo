package com.example.b2s10.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAccountRequest {

    @NotNull
    private Long userId;

    @NotNull
    @Min(0)
    private Double balance;
}
