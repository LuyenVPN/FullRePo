package com.example.project.service.impl;

import com.example.project.dto.medical.MedicalRecordRequest;
import com.example.project.dto.medical.PrescriptionMedicineRequest;
import com.example.project.entity.*;
import com.example.project.enums.AppointmentStatus;
import com.example.project.enums.PrescriptionStatus;
import com.example.project.repository.*;
import com.example.project.service.MedicalRecordService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicalRecordServiceImpl implements MedicalRecordService {

    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionDetailRepository prescriptionDetailRepository;
    private final MedicineRepository medicineRepository;

    // explicit constructor (không dùng Lombok)
    public MedicalRecordServiceImpl(
            AppointmentRepository appointmentRepository,
            MedicalRecordRepository medicalRecordRepository,
            PrescriptionRepository prescriptionRepository,
            PrescriptionDetailRepository prescriptionDetailRepository,
            MedicineRepository medicineRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.prescriptionDetailRepository = prescriptionDetailRepository;
        this.medicineRepository = medicineRepository;
    }

    @Override
    public List<MedicalRecord> getPatientMedicalRecords(String username) {
        return medicalRecordRepository.findByAppointmentPatientUsername(username);
    }

    @Override
    @Transactional
    public void createMedicalRecord(MedicalRecordRequest request) {
        Appointment appointment = appointmentRepository
                .findById(request.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        // CONFIRMED -> SCHEDULED (enum values: SCHEDULED, COMPLETED, CANCELLED)
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new RuntimeException("Appointment invalid - must be SCHEDULED");
        }

        MedicalRecord medicalRecord = MedicalRecord.builder()
                .appointment(appointment)
                .diagnosis(request.getDiagnosis())
                .build();

        medicalRecord = medicalRecordRepository.save(medicalRecord);

        // PENDING_DISPENSE không tồn tại -> dùng PENDING
        Prescription prescription = Prescription.builder()
                .medicalRecord(medicalRecord)
                .status(PrescriptionStatus.PENDING)
                .build();

        prescription = prescriptionRepository.save(prescription);

        if (request.getMedicines() != null && !request.getMedicines().isEmpty()) {
            for (PrescriptionMedicineRequest item : request.getMedicines()) {
                // Convert Integer to Long vì Medicine.id là Long
                Medicine medicine = medicineRepository
                        .findById(Long.valueOf(item.getMedicineId()))
                        .orElseThrow(() -> new RuntimeException("Medicine not found: " + item.getMedicineId()));

                PrescriptionDetail detail = PrescriptionDetail.builder()
                        .prescription(prescription)
                        .medicine(medicine)
                        .quantity(item.getQuantity())
                        .build();

                prescriptionDetailRepository.save(detail);
            }
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
    }
}
