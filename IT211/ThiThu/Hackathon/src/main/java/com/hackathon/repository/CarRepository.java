package com.hackathon.repository;

import com.hackathon.entity.Car;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, Long> {
    Page<Car> findByModelContainingIgnoreCaseOrBrandContainingIgnoreCase(
            String model,
            String brand,
            Pageable pageable
    );
}
