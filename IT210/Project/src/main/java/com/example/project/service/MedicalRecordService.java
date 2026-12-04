package com.example.project.service;

import com.example.project.dto.medical.MedicalRecordRequest;
import com.example.project.entity.MedicalRecord;

import java.util.List;

public interface MedicalRecordService {
    List<MedicalRecord> getPatientMedicalRecords(String username);
    void createMedicalRecord(MedicalRecordRequest request);
}
