package com.example.project.dto.appointment;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AppointmentRequest {
    private Long doctorId;
    private Integer specialtyId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
