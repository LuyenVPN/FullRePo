package com.example.project.controller;

import com.example.project.dto.appointment.AppointmentRequest;
import com.example.project.service.AppointmentService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/patient")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/appointments")
    public String appointments(Authentication authentication, Model model) {
        model.addAttribute("appointments", appointmentService.getPatientAppointments(authentication.getName()));
        return "patient/appointments";
    }

    @GetMapping("/appointments/create")
    public String createPage(Model model) {
        model.addAttribute("appointmentRequest", new AppointmentRequest());
        return "patient/create-appointment";
    }

    @PostMapping("/appointments/create")
    public String create(@ModelAttribute AppointmentRequest request, Authentication authentication) {
        appointmentService.createAppointment(request, authentication.getName());
        return "redirect:/patient/appointments";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(@PathVariable Integer id, Authentication authentication) {
        appointmentService.cancelAppointment(id, authentication.getName());
        return "redirect:/patient/appointments";
    }
}
