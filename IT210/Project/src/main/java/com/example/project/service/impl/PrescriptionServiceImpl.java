package com.example.project.service.impl;

import com.example.project.entity.Medicine;
import com.example.project.entity.Prescription;
import com.example.project.entity.PrescriptionDetail;
import com.example.project.enums.PrescriptionStatus;
import com.example.project.repository.*;
import com.example.project.service.PrescriptionService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionDetailRepository prescriptionDetailRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    public PrescriptionServiceImpl(
            PrescriptionRepository prescriptionRepository,
            PrescriptionDetailRepository prescriptionDetailRepository,
            MedicineRepository medicineRepository,
            UserRepository userRepository
    ) {
        this.prescriptionRepository = prescriptionRepository;
        this.prescriptionDetailRepository = prescriptionDetailRepository;
        this.medicineRepository = medicineRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void dispensePrescription(
            Integer prescriptionId,
            String adminUsername
    ) {
        Prescription prescription = prescriptionRepository
                .findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Prescription not found"));

        List<PrescriptionDetail> details =
                prescriptionDetailRepository.findByPrescriptionId(prescriptionId);

        // Kiểm tra stock trước khi trừ
        for (PrescriptionDetail detail : details) {
            Medicine medicine = detail.getMedicine();
            if (medicine.getStock() == null || medicine.getStock() < detail.getQuantity()) {
                prescription.setStatus(PrescriptionStatus.PENDING);
                prescriptionRepository.save(prescription);
                throw new RuntimeException("Medicine out of stock: " + medicine.getName());
            }
        }

        // Trừ stock từng medicine
        for (PrescriptionDetail detail : details) {
            Medicine medicine = detail.getMedicine();
            medicine.setStock(medicine.getStock() - detail.getQuantity());
            medicineRepository.save(medicine);
        }

        prescription.setStatus(PrescriptionStatus.DISPENSED);
        prescriptionRepository.save(prescription);
    }
}
