package com.example.miniprojectss13.dto;

import java.time.LocalDate;

public record ReservationResponse(
        Long id, String guestName, String status, LocalDate checkInDate, LocalDate checkOutDate
) {
}
