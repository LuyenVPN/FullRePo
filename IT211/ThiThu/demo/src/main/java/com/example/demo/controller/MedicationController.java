package com.example.demo.controller;

import com.example.demo.dto.request.*;
import com.example.demo.dto.response.MedicationResponse;
import com.example.demo.service.MedicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/medications")
@RequiredArgsConstructor
public class MedicationController {

    private final MedicationService medicationService;

    @PostMapping
    public MedicationResponse create(
            @Valid @RequestBody MedicationCreateRequest request
    ) {
        return medicationService.create(request);
    }

    @GetMapping
    public Page<MedicationResponse> getAll(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return medicationService.getAll(keyword, page, size);
    }

    @PutMapping("/{id}")
    public MedicationResponse update(
            @PathVariable Long id,
            @Valid @RequestBody MedicationUpdateRequest request
    ) {
        return medicationService.update(id, request);
    }

    @PatchMapping("/{id}")
    public MedicationResponse patch(
            @PathVariable Long id,
            @Valid @RequestBody MedicationPatchRequest request
    ) {
        return medicationService.patch(id, request);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {

        medicationService.delete(id);

        return "Deleted successfully";
    }
}
