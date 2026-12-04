package com.example.project.service.impl;

import com.example.project.dto.medicine.MedicineDto;
import com.example.project.entity.Medicine;
import com.example.project.repository.MedicineRepository;
import com.example.project.service.MedicineService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicineServiceImpl implements MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineServiceImpl(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @Override
    @Transactional
    public MedicineDto create(MedicineDto dto) {
        Medicine m = Medicine.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .unit(dto.getUnit())
                .stock(dto.getStock() != null ? dto.getStock() : 0)
                .price(dto.getPrice() != null ? dto.getPrice() : 0.0)
                .build();
        m = medicineRepository.save(m);
        return toDto(m);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicineDto> findAll() {
        return medicineRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MedicineDto findById(Long id) {
        return medicineRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));
    }

    @Override
    @Transactional
    public MedicineDto update(Long id, MedicineDto dto) {
        Medicine m = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));
        m.setName(dto.getName());
        m.setCode(dto.getCode());
        m.setUnit(dto.getUnit());
        if (dto.getStock() != null) m.setStock(dto.getStock());
        if (dto.getPrice() != null) m.setPrice(dto.getPrice());
        m = medicineRepository.save(m);
        return toDto(m);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!medicineRepository.existsById(id)) {
            throw new RuntimeException("Medicine not found");
        }
        medicineRepository.deleteById(id);
    }

    private MedicineDto toDto(Medicine m) {
        MedicineDto dto = new MedicineDto();
        dto.setId(m.getId());
        dto.setName(m.getName());
        dto.setCode(m.getCode());
        dto.setUnit(m.getUnit());
        dto.setStock(m.getStock());
        dto.setPrice(m.getPrice());
        return dto;
    }
}
