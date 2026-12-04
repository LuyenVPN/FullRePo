package com.example.project.service.impl;

import com.example.project.entity.Medicine;
import com.example.project.entity.Payment;
import com.example.project.entity.Appointment;
import com.example.project.enums.AppointmentStatus;
import com.example.project.enums.PaymentStatus;
import com.example.project.repository.AppointmentRepository;
import com.example.project.repository.MedicineRepository;
import com.example.project.repository.PaymentRepository;
import com.example.project.service.DashboardService;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicineRepository medicineRepository;

    // explicit constructor (không dùng Lombok)
    public DashboardServiceImpl(
            PaymentRepository paymentRepository,
            AppointmentRepository appointmentRepository,
            MedicineRepository medicineRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicineRepository = medicineRepository;
    }

    @Override
    public List<Map<String, Object>> getMonthlyRevenue() {
        Map<YearMonth, Double> grouped = paymentRepository.findAll().stream()
                .filter(p -> p.getStatus() != null && "SUCCESS".equalsIgnoreCase(p.getStatus()))
                .collect(Collectors.groupingBy(
                        p -> YearMonth.from(p.getCreatedAt()),
                        Collectors.summingDouble(p -> p.getAmount() == null ? 0.0 : p.getAmount())
                ));

        return grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("month", e.getKey().format(DateTimeFormatter.ofPattern("yyyy-MM")));
                    m.put("revenue", e.getValue());
                    return m;
                })
                .toList();
    }

    @Override
    public List<Map<String, Object>> getTopDoctors() {
        Map<String, Long> grouped = appointmentRepository.findAll().stream()
                .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
                .collect(Collectors.groupingBy(
                        a -> a.getDoctor().getUsername(),
                        Collectors.counting()
                ));

        return grouped.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(5)
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("doctor", e.getKey());
                    m.put("count", e.getValue());
                    return m;
                })
                .toList();
    }

    @Override
    public List<Map<String, Object>> getAppointmentStats() {
        Map<AppointmentStatus, Long> grouped = appointmentRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Appointment::getStatus,
                        Collectors.counting()
                ));

        return grouped.entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("status", e.getKey().name());
                    m.put("count", e.getValue());
                    return m;
                })
                .toList();
    }

    @Override
    public List<Map<String, Object>> getLowStockMedicines() {
        // Medicine chỉ có field "stock", không có getMinimumStockLevel() hay getStockQuantity()
        // Hiển thị những medicine có stock < 10 (ngưỡng tùy ý)
        int lowStockThreshold = 10;

        return medicineRepository.findAll().stream()
                .filter(m -> m.getStock() != null && m.getStock() < lowStockThreshold)
                .map(m -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", m.getId());
                    map.put("name", m.getName());
                    map.put("stock", m.getStock());
                    map.put("code", m.getCode());
                    return map;
                })
                .toList();
    }
}
