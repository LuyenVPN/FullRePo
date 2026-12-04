package com.example.project.dto.medical;

import lombok.Data;

@Data
public class PrescriptionMedicineRequest {
    private Long medicineId;
    private Integer quantity;
    private String usageInstruction;
}
