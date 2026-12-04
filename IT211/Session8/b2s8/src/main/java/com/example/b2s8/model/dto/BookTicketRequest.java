package com.example.b2s8.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BookTicketRequest {

    @NotBlank(message = "Passenger name cannot be blank")
    private String passengerName;

    @NotBlank(message = "Flight number cannot be blank")
    private String flightNumber;
}
