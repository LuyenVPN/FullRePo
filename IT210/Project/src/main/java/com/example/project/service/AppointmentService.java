package com.example.project.service;

import com.example.project.dto.appointment.AppointmentRequest;
import com.example.project.entity.Appointment;

import java.util.List;

public interface AppointmentService {
    List<Appointment> getWaitingAppointments(String doctorUsername);
    List<Appointment> getPatientAppointments(String username);
    void cancelAppointment(Integer appointmentId, String username);
    void createAppointment(AppointmentRequest request, String username);
}
