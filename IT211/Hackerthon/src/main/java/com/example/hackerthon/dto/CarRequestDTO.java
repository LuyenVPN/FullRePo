package com.example.hackerthon.dto;

import com.example.hackerthon.entity.CarStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CarRequestDTO {
    @NotBlank(message = "Model không được để trống")
    private String model;
    @NotBlank(message = "Brand không được để trống")
    private String brand;
    @DecimalMin(value = "0.1", inclusive = false, message = "Price phải lớn hơn 0")
    private Double price;
    @Enumerated(EnumType.STRING)
    private CarStatus status;
}
