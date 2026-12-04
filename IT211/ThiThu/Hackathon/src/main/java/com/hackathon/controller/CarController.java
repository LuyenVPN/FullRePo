package com.hackathon.controller;

import com.hackathon.dto.CarRequestDTO;
import com.hackathon.dto.CarResponseDTO;
import com.hackathon.service.CarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @PostMapping
    public CarResponseDTO create(
            @Valid @RequestBody CarRequestDTO dto
    ) {
        return carService.create(dto);
    }

    @GetMapping
    public Page<CarResponseDTO> getAll(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return carService.getAll(keyword, page, size);
    }

    @PutMapping("/{id}")
    public CarResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody CarRequestDTO dto
    ) {
        return carService.update(id, dto);
    }

    @PatchMapping("/{id}")
    public CarResponseDTO patch(
            @PathVariable Long id,
            @Valid @RequestBody CarRequestDTO dto
    ) {
        return carService.patch(id, dto);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {

        carService.delete(id);

        return "Xóa xe thành công";
    }
}
