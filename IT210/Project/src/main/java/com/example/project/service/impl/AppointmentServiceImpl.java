package com.example.project.service.impl;

import com.example.project.dto.appointment.AppointmentRequest;
import com.example.project.entity.Appointment;
import com.example.project.entity.User;
import com.example.project.enums.AppointmentStatus;
import com.example.project.enums.PaymentStatus;
import com.example.project.repository.AppointmentRepository;
import com.example.project.repository.UserRepository;
import com.example.project.service.AppointmentService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    // explicit constructor (không dùng Lombok)
    public AppointmentServiceImpl(
            AppointmentRepository appointmentRepository,
            UserRepository userRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Appointment> getWaitingAppointments(String doctorUsername) {
        User doctor = userRepository.findByUsername(doctorUsername)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        return appointmentRepository.findByDoctorAndStatus(
                doctor,
                AppointmentStatus.SCHEDULED
        );
    }

    @Override
    public List<Appointment> getPatientAppointments(String username) {
        User patient = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        return appointmentRepository.findByPatient(patient);
    }

    @Override
    @Transactional
    public void cancelAppointment(
            Integer appointmentId,
            String username
    ) {
        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (!appointment.getPatient().getUsername().equals(username)) {
            throw new RuntimeException("You cannot cancel this appointment");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new RuntimeException("Appointment already canceled");
        }

        if (appointment.getStartTime() != null &&
                appointment.getStartTime().isBefore(LocalDateTime.now().plusHours(24))) {
            throw new RuntimeException("Cannot cancel within 24 hours");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelReason("Canceled by patient");

        appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public void createAppointment(
            AppointmentRequest request,
            String username
    ) {
        User patient = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        // Convert Integer to Long vì User.id là Long
        User doctor = userRepository.findById(Long.valueOf(request.getDoctorId()))
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        if (request.getStartTime() != null &&
                request.getStartTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot book in the past");
        }

        if (request.getEndTime() != null
                && request.getEndTime().isBefore(request.getStartTime())) {
            throw new RuntimeException("End time must be after start time");
        }

        boolean exists = appointmentRepository.existsByDoctorAndStartTimeAndStatusNot(
                doctor,
                request.getStartTime(),
                AppointmentStatus.CANCELLED
        );

        if (exists) {
            throw new RuntimeException("Doctor already booked");
        }

        Appointment appointment = Appointment.builder()
                .appointmentCode(UUID.randomUUID().toString().substring(0, 8))
                .patient(patient)
                .doctor(doctor)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(AppointmentStatus.SCHEDULED)
                .paymentStatus(PaymentStatus.UNPAID)
                .createdAt(LocalDateTime.now())
                .build();

        appointmentRepository.save(appointment);
    }
}
