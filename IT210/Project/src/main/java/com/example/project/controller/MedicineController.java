package com.example.project.controller;

import com.example.project.dto.medicine.MedicineDto;
import com.example.project.service.MedicineService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/medicines")
public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @GetMapping
    public String listMedicines(Model model) {
        model.addAttribute("medicines", medicineService.findAll());
        return "admin/medicines";
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        model.addAttribute("medicine", new MedicineDto());
        return "admin/medicine-form";
    }

    @PostMapping
    public String create(@ModelAttribute MedicineDto medicine) {
        medicineService.create(medicine);
        return "redirect:/admin/medicines";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Long id, Model model) {
        model.addAttribute("medicine", medicineService.findById(id));
        return "admin/medicine-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute MedicineDto medicine) {
        medicineService.update(id, medicine);
        return "redirect:/admin/medicines";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        medicineService.delete(id);
        return "redirect:/admin/medicines";
    }
}
