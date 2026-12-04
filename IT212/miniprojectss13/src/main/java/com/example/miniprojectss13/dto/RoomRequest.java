package com.example.miniprojectss13.dto;


import jakarta.validation.constraints.NotBlank;

public record RoomRequest(
        @NotBlank(message = "Room number is required")
        String roomNumber,
        @NotBlank(message = "Status is required")
        String status
) {}
