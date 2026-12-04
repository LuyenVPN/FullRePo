package com.example.miniprojectss13.controller;

import com.example.miniprojectss13.response.ApiResponse;
import com.example.miniprojectss13.dto.ReservationRequest;
import com.example.miniprojectss13.dto.ReservationResponse;
import com.example.miniprojectss13.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@Tag(name = "Booking", description = "APIs for guest reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @Operation(summary = "Create a new reservation")
    public ApiResponse<ReservationResponse> createReservation(@Valid @RequestBody ReservationRequest request) {
        return ApiResponse.success(reservationService.createReservation(request));
    }
}
