package com.example.project.controller;

import com.example.project.service.AppointmentService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/doctor")
public class DoctorController {

    private final AppointmentService appointmentService;

    public DoctorController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("waitingAppointments", appointmentService.getWaitingAppointments(authentication.getName()));
        return "doctor/dashboard";
    }

    @GetMapping("/waiting-patients")
    public String waitingPatients(Authentication authentication, Model model) {
        model.addAttribute("waitingAppointments", appointmentService.getWaitingAppointments(authentication.getName()));
        return "doctor/waiting-patients";
    }

    @GetMapping("/profile")
    public String profile() {
        return "doctor/profile";
    }
}
