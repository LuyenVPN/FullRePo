package com.example.demo.service.impl;

import com.example.demo.dto.request.*;
import com.example.demo.dto.response.MedicationResponse;
import com.example.demo.entity.Medication;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.MedicationRepository;
import com.example.demo.service.MedicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MedicationServiceImpl implements MedicationService {

    private final MedicationRepository medicationRepository;

    @Override
    public MedicationResponse create(MedicationCreateRequest request) {

        Medication medication = Medication.builder()
                .name(request.getName())
                .manufacturer(request.getManufacturer())
                .price(request.getPrice())
                .status(request.getStatus())
                .isDeleted(false)
                .build();

        medicationRepository.save(medication);

        return mapToResponse(medication);
    }

    @Override
    public Page<MedicationResponse> getAll(
            String keyword,
            int page,
            int size
    ) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Medication> medications =
                medicationRepository
                        .findByIsDeletedFalseAndNameContainingIgnoreCaseOrManufacturerContainingIgnoreCase(
                                keyword,
                                keyword,
                                pageable
                        );

        return medications.map(this::mapToResponse);
    }

    @Override
    public MedicationResponse update(
            Long id,
            MedicationUpdateRequest request
    ) {

        Medication medication = medicationRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Medication not found"));

        medication.setName(request.getName());
        medication.setManufacturer(request.getManufacturer());
        medication.setPrice(request.getPrice());
        medication.setStatus(request.getStatus());

        medicationRepository.save(medication);

        return mapToResponse(medication);
    }

    @Override
    public MedicationResponse patch(
            Long id,
            MedicationPatchRequest request
    ) {

        Medication medication = medicationRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Medication not found"));

        if (request.getName() != null) {
            medication.setName(request.getName());
        }

        if (request.getManufacturer() != null) {
            medication.setManufacturer(request.getManufacturer());
        }

        if (request.getPrice() != null) {
            medication.setPrice(request.getPrice());
        }

        if (request.getStatus() != null) {
            medication.setStatus(request.getStatus());
        }

        medicationRepository.save(medication);

        return mapToResponse(medication);
    }

    @Override
    public void delete(Long id) {

        Medication medication = medicationRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Medication not found"));

        medication.setIsDeleted(true);

        medicationRepository.save(medication);
    }

    private MedicationResponse mapToResponse(Medication medication) {

        return MedicationResponse.builder()
                .id(medication.getId())
                .name(medication.getName())
                .manufacturer(medication.getManufacturer())
                .price(medication.getPrice())
                .status(medication.getStatus())
                .build();
    }
}
