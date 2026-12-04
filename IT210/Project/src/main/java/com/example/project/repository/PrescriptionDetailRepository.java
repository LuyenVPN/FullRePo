package com.example.project.repository;

import com.example.project.entity.PrescriptionDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionDetailRepository
        extends JpaRepository<PrescriptionDetail, Integer> {

    List<PrescriptionDetail> findByPrescriptionId(Integer prescriptionId);
}
