package com.hackathon.dto;

import com.hackathon.entity.CarStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CarRequestDTO {
    @NotBlank(message = "Model không đc để trống")
    private String model;
    @NotBlank(message = "Brand không đc để trống")
    private String brand;
    @DecimalMin(value = "0.1", message = "Giá xe phải lớn hơn 0")
    private Double price;
    @Enumerated(EnumType.STRING)
    private CarStatus status;
}
