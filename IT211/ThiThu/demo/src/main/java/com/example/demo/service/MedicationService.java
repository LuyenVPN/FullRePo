package com.example.demo.service;

import com.example.demo.dto.request.*;
import com.example.demo.dto.response.MedicationResponse;
import org.springframework.data.domain.Page;

public interface MedicationService {

    MedicationResponse create(MedicationCreateRequest request);

    Page<MedicationResponse> getAll(
            String keyword,
            int page,
            int size
    );

    MedicationResponse update(
            Long id,
            MedicationUpdateRequest request
    );

    MedicationResponse patch(
            Long id,
            MedicationPatchRequest request
    );

    void delete(Long id);
}
