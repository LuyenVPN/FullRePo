package com.example.hackerthon.service;

import com.example.hackerthon.dto.CarRequestDTO;
import com.example.hackerthon.dto.CarResponseDTO;
import org.springframework.data.domain.Page;

public interface CarService {
    CarResponseDTO create(CarRequestDTO dto);
    Page<CarResponseDTO> getAll(String search, int page, int size);
    CarResponseDTO update(Long id, CarRequestDTO dto);
    CarResponseDTO patch(Long id, CarRequestDTO dto);
        void delete(Long id);
}
