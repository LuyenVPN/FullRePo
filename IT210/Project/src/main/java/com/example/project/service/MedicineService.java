package com.example.project.service;

import com.example.project.dto.medicine.MedicineDto;
import java.util.List;

public interface MedicineService {
    MedicineDto create(MedicineDto dto);
    List<MedicineDto> findAll();
    MedicineDto findById(Long id);
    MedicineDto update(Long id, MedicineDto dto);
    void delete(Long id);
}
