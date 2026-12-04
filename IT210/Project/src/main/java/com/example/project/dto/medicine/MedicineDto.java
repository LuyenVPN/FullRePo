package com.example.project.dto.medicine;

import lombok.Data;

@Data
public class MedicineDto {
    private Long id;
    private String name;
    private String code;
    private String unit;
    private Integer stock;
    private Double price;
}
