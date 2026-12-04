package com.example.b2s8.controller;


import com.example.b2s8.model.dto.BookTicketRequest;
import com.example.b2s8.model.entity.Ticket;
import com.example.b2s8.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping("/book")
    public Ticket bookTicket(@Valid @RequestBody BookTicketRequest request) {

        return ticketService.bookTicket(request);
    }

    @PostMapping("/cancel/{ticketId}")
    public Ticket cancelTicket(@PathVariable Long ticketId) {

        return ticketService.cancelTicket(ticketId);
    }
}
