package com.example.project.repository;

import com.example.project.entity.Appointment;
import com.example.project.entity.User;
import com.example.project.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Integer> {

    boolean existsByDoctorAndStartTimeAndStatusNot(
            User doctor,
            LocalDateTime startTime,
            AppointmentStatus status
    );

    List<Appointment> findByPatient(User patient);

    List<Appointment> findByDoctorAndStatus(
            User doctor,
            AppointmentStatus status
    );

    List<Appointment> findByStatus(AppointmentStatus status);
}
