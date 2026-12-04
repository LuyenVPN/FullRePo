package com.hackathon.dto;

import com.hackathon.entity.CarStatus;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarResponseDTO {
    private Long id;
    private String model;
    private String brand;
    private Double price;
    @Enumerated(EnumType.STRING)
    private CarStatus status;
}
