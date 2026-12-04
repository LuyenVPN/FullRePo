package com.example.project.controller;

import com.example.project.enums.PrescriptionStatus;
import com.example.project.repository.PrescriptionRepository;
import com.example.project.service.PrescriptionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/prescriptions")
public class PrescriptionController {

    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionService prescriptionService;

    public PrescriptionController(
            PrescriptionRepository prescriptionRepository,
            PrescriptionService prescriptionService
    ) {
        this.prescriptionRepository = prescriptionRepository;
        this.prescriptionService = prescriptionService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("prescriptions", prescriptionRepository.findAll());
        return "admin/prescriptions";
    }

    @GetMapping("/{id}/approve")
    public String approve(@PathVariable Integer id, Authentication authentication) {
        prescriptionService.dispensePrescription(id, authentication.getName());
        return "redirect:/admin/prescriptions";
    }

    @GetMapping("/{id}/reject")
    public String reject(@PathVariable Integer id) {
        prescriptionRepository.findById(id).ifPresent(p -> {
            p.setStatus(PrescriptionStatus.CANCELLED);
            prescriptionRepository.save(p);
        });
        return "redirect:/admin/prescriptions";
    }

    @GetMapping("/{id}/details")
    public String details(@PathVariable Integer id) {
        return "redirect:/admin/prescriptions";
    }
}
