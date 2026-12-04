package com.example.demo.dto.request;

import com.example.demo.entity.MedicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedicationCreateRequest {

    @NotBlank(message = "name must not be blank")
    private String name;

    @NotBlank(message = "manufacturer must not be blank")
    private String manufacturer;

    @Positive(message = "price must be greater than 0")
    private Double price;

    private MedicationStatus status;
}
