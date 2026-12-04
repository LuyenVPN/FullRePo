package com.hackathon.service.impl;

import com.hackathon.dto.CarRequestDTO;
import com.hackathon.dto.CarResponseDTO;
import com.hackathon.entity.Car;
import com.hackathon.exception.CarNotFoundException;
import com.hackathon.repository.CarRepository;
import com.hackathon.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

        private final CarRepository carRepository;

        @Override
        public CarResponseDTO create(CarRequestDTO dto) {

            Car car = Car.builder()
                    .brand(dto.getBrand())
                    .model(dto.getModel())
                    .price(dto.getPrice())
                    .status(dto.getStatus())
                    .is_deleted(false)
                    .build();

            carRepository.save(car);

            return CarResponseDTO.builder()
                    .id(car.getId())
                    .brand(car.getBrand())
                    .model(car.getModel())
                    .price(car.getPrice())
                    .status(car.getStatus())
                    .build();
        }

        @Override
        public Page<CarResponseDTO> getAll(String keyword, int page, int size) {

            Pageable pageable = PageRequest.of(page, size);

            Page<Car> cars =
                    carRepository.findByModelContainingIgnoreCaseOrBrandContainingIgnoreCase(
                            keyword,
                            keyword,
                            pageable
                    );
            return cars.map(car -> CarResponseDTO.builder()
                    .id(car.getId())
                    .brand(car.getBrand())
                    .model(car.getModel())
                    .price(car.getPrice())
                    .status(car.getStatus())
                    .build());

        }

        @Override
        public CarResponseDTO update(Long id, CarRequestDTO dto) {

            Car car = carRepository.findById(id)
                    .orElseThrow(() ->
                            new CarNotFoundException("Không tìm thấy xe"));

            car.setBrand(dto.getBrand());
            car.setModel(dto.getModel());
            car.setPrice(dto.getPrice());
            car.setStatus(dto.getStatus());

            carRepository.save(car);
            return CarResponseDTO.builder()
                    .brand(car.getBrand())
                    .model(car.getModel())
                    .price(car.getPrice())
                    .status(car.getStatus())
                    .build();
        }

        @Override
        public CarResponseDTO patch(Long id, CarRequestDTO dto) {
            {

                Car car = carRepository.findById(id)
                        .orElseThrow(() ->
                                new CarNotFoundException("Không tìm thấy xe"));

                if (dto.getBrand() != null) {
                    car.setBrand(dto.getBrand());
                }

                if (dto.getModel() != null) {
                    car.setModel(dto.getModel());
                }

                if (dto.getPrice() != null) {
                    car.setPrice(dto.getPrice());
                }

                if (dto.getStatus() != null) {
                    car.setStatus(dto.getStatus());
                }

                carRepository.save(car);
            return CarResponseDTO.builder()
                        .id(car.getId())
                        .brand(car.getBrand())
                        .model(car.getModel())
                        .price(car.getPrice())
                        .status(car.getStatus())
                        .build();
            }
        }

    @Override
    public void delete(Long id) {

        Car car = carRepository.findById(id)
                .orElseThrow(() ->
                        new CarNotFoundException("Không tìm thấy xe"));

        car.setIs_deleted(true);

        carRepository.save(car);
    }
}
