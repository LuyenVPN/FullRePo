package com.example.hackerthon.service.impl;

import com.example.hackerthon.dto.CarRequestDTO;
import com.example.hackerthon.dto.CarResponseDTO;
import com.example.hackerthon.entity.Car;
import com.example.hackerthon.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CarServiceImpl {
    private final CarRepository carRepository;
    @Override
    public CarResponseDTO create(CarRequestDTO dto) {
        Car car = Car.builder()
                .model(dto.getModel())
                .brand(dto.getBrand())
                .price(dto.getPrice())
                .status(dto.getStatus())
                .build();
        carRepository.save(car);
        return CarResponseDTO.builder()
                .id(car.getId())
                .model(car.getModel())
                .brand(car.getBrand())
                .price(car.getPrice())
                .status(car.getStatus())
                .build();
    }
    @Override
    public Page<CarResponseDTO> getAll(String search, int page, int size) {
        return carRepository.findbyModelContainingIgnoreCaseOrBrandContainingIgnoreCase(
                search, search, PageRequest.of(page, size))
                .map(car -> CarResponseDTO.builder()
                        .id(car.getId())
                        .model(car.getModel())
                        .brand(car.getBrand())
                        .price(car.getPrice())
                        .status(car.getStatus())
                        .build());
    }
    @Override
    public CarResponseDTO update(Long id, CarRequestDTO dto) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found"));
        car.setModel(dto.getModel());
        car.setBrand(dto.getBrand());
        car.setPrice(dto.getPrice());
        car.setStatus(dto.getStatus());
        carRepository.save(car);
        return CarResponseDTO.builder()
                .id(car.getId())
                .model(car.getModel())
                .brand(car.getBrand())
                .price(car.getPrice())
                .status(car.getStatus())
                .build();
    }
    @Override
    public CarResponseDTO patch(Long id, CarRequestDTO dto) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found"));
        if (dto.getModel() != null) car.setModel(dto.getModel());
        if (dto.getBrand() != null) car.setBrand(dto.getBrand());
        if (dto.getPrice() != null) car.setPrice(dto.getPrice());
        if (dto.getStatus() != null) car.setStatus(dto.getStatus());
        carRepository.save(car);
        return CarResponseDTO.builder()
                .id(car.getId())
                .model(car.getModel())
                .brand(car.getBrand())
                .price(car.getPrice())
                .status(car.getStatus())
                .build();
    }
    @Override
    public void delete(Long id) {
        Car  car = carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found"));
        carRepository.delete(car);
    }
}
