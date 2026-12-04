package com.example.project.repository;

import com.example.project.entity.Prescription;
import com.example.project.enums.PrescriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionRepository
        extends JpaRepository<Prescription, Integer> {

    List<Prescription> findByStatus(PrescriptionStatus status);
}
