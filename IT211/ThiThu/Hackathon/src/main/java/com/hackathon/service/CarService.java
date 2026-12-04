package com.hackathon.service;

import com.hackathon.dto.CarRequestDTO;
import com.hackathon.dto.CarResponseDTO;
import com.hackathon.entity.Car;
import org.springframework.data.domain.Page;

import java.util.List;

public interface CarService {

    CarResponseDTO create(CarRequestDTO dto);
    Page<CarResponseDTO> getAll(String keyword, int page, int size);
    CarResponseDTO update(Long id, CarRequestDTO dto);
    CarResponseDTO patch(Long id, CarRequestDTO dto);
    void delete(Long id);
}
