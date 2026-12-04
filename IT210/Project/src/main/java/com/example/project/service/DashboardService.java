package com.example.project.service;

import java.util.List;
import java.util.Map;

public interface DashboardService {
    List<Map<String, Object>> getMonthlyRevenue();
    List<Map<String, Object>> getTopDoctors();
    List<Map<String, Object>> getAppointmentStats();
    List<Map<String, Object>> getLowStockMedicines();
}
