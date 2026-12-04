package com.example.b2s8.service;


import com.example.b2s8.model.dto.BookTicketRequest;
import com.example.b2s8.model.entity.Flight;
import com.example.b2s8.model.entity.Ticket;
import com.example.b2s8.repository.FlightRepository;
import com.example.b2s8.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    public Ticket bookTicket(BookTicketRequest request) {

        Flight flight = flightRepository
                .findByFlightNumber(request.getFlightNumber())
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("No seats available");
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Ticket ticket = Ticket.builder()
                .passengerName(request.getPassengerName())
                .flightId(flight.getId())
                .status("BOOKED")
                .build();

        return ticketRepository.save(ticket);
    }

    public Ticket cancelTicket(Long ticketId) {

        Ticket ticket = ticketRepository
                .findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        ticket.setStatus("CANCELED");

        return ticketRepository.save(ticket);
    }
}