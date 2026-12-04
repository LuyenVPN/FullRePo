package com.example.b2s12.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class Drug {

    @NotBlank(message = "Tên thuốc không được để trống")
    private String name;

    @Min(value = 1, message = "Giá phải lớn hơn 0")
    private int price;
}
