package com.example.project.scheduler;

import com.example.project.entity.Appointment;
import com.example.project.enums.AppointmentStatus;
import com.example.project.repository.AppointmentRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class AppointmentScheduler {

    private final AppointmentRepository appointmentRepository;

    // explicit constructor (không dùng Lombok) để chắc chắn bean được khởi tạo
    public AppointmentScheduler(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    // chạy hàng ngày vào 00:00
    @Scheduled(cron = "0 0 0 * * *")
    public void cancelOverdueAppointments() {
        // Lấy các appointment đang ở trạng thái SCHEDULED (chưa khám)
        List<Appointment> appointments = appointmentRepository.findByStatus(AppointmentStatus.SCHEDULED);

        for (Appointment appointment : appointments) {
            // Nếu startTime đã trôi qua hơn 24 giờ (quá hạn) -> tự động hủy
            if (appointment.getStartTime() != null &&
                    appointment.getStartTime().isBefore(LocalDateTime.now().minusDays(1))) {
                appointment.setStatus(AppointmentStatus.CANCELLED);
                appointment.setCancelReason("Auto canceled by scheduler");
                appointmentRepository.save(appointment);
            }
        }
    }
}
