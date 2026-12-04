package com.example.project.dto.medical;

import lombok.Data;
import java.util.List;

@Data
public class MedicalRecordRequest {
    private Integer appointmentId;
    private String diagnosis;
    private List<PrescriptionMedicineRequest> medicines;
}
