package com.example.project.controller;

import com.example.project.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/statistics")
public class StatisticsController {

    private final DashboardService dashboardService;

    public StatisticsController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String statistics(Model model) {
        model.addAttribute("monthlyRevenue", dashboardService.getMonthlyRevenue());
        model.addAttribute("topDoctors", dashboardService.getTopDoctors());
        model.addAttribute("appointmentStats", dashboardService.getAppointmentStats());
        model.addAttribute("lowStockMedicines", dashboardService.getLowStockMedicines());
        return "admin/statistics";
    }
}
