package com.example.hackerthon.dto;

import com.example.hackerthon.entity.CarStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jdk.jshell.Snippet;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarResponseDTO {
    private Long id;
    private String model;
    private String brand;
    private Double price;
    @Enumerated(EnumType.STRING)
    private CarStatus status;
}
