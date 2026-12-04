package com.example.demo.dto.response;

import com.example.demo.entity.MedicationStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MedicationResponse {

    private Long id;

    private String name;

    private String manufacturer;

    private Double price;

    private MedicationStatus status;
}
