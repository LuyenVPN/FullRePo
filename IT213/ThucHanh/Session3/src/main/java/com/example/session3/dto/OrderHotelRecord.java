package com.example.session3.dto;

import java.time.LocalDate;

public record OrderHotelRecord(
        String customerName, String address, String phone,
        String roomType, String duration, LocalDate receiveRoomDate, String hotelName) {
}
