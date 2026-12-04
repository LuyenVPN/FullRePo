package com.example.project.controller;

import com.example.project.enums.Role;
import com.example.project.repository.AppointmentRepository;
import com.example.project.repository.MedicalRecordRepository;
import com.example.project.repository.MedicineRepository;
import com.example.project.repository.UserRepository;
import com.example.project.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    public DashboardController(
            DashboardService dashboardService,
            UserRepository userRepository,
            MedicineRepository medicineRepository,
            AppointmentRepository appointmentRepository,
            MedicalRecordRepository medicalRecordRepository
    ) {
        this.dashboardService = dashboardService;
        this.userRepository = userRepository;
        this.medicineRepository = medicineRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicalRecordRepository = medicalRecordRepository;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("monthlyRevenue", dashboardService.getMonthlyRevenue());
        model.addAttribute("topDoctors", dashboardService.getTopDoctors());
        model.addAttribute("appointmentStats", dashboardService.getAppointmentStats());
        model.addAttribute("lowStockMedicines", dashboardService.getLowStockMedicines());

        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalPatients", userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.PATIENT)
                .count());
        model.addAttribute("totalDoctors", userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.DOCTOR)
                .count());
        model.addAttribute("totalMedicines", medicineRepository.count());
        model.addAttribute("totalAppointments", appointmentRepository.count());
        model.addAttribute("totalMedicalRecords", medicalRecordRepository.count());

        return "admin/dashboard";
    }
}
