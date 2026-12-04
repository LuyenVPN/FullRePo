package com.example.project.controller;

import com.example.project.service.AppointmentService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/patient")
public class PatientController {

    private final AppointmentService appointmentService;

    public PatientController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("appointments", appointmentService.getPatientAppointments(authentication.getName()));
        return "patient/dashboard";
    }

    @GetMapping("/medical-history")
    public String medicalHistory() {
        return "patient/medical-history";
    }

    @GetMapping("/profile")
    public String profile() {
        return "patient/profile";
    }
}
