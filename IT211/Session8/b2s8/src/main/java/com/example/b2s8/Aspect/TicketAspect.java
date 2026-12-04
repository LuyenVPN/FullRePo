package com.example.b2s8.Aspect;
import com.example.b2s8.model.dto.BookTicketRequest;
import com.example.b2s8.model.entity.ErrorLog;
import com.example.b2s8.model.entity.Flight;
import com.example.b2s8.model.entity.Ticket;
import com.example.b2s8.repository.ErrorLogRepository;
import com.example.b2s8.repository.FlightRepository;
import com.example.b2s8.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class TicketAspect {

    private final ErrorLogRepository errorLogRepository;
    private final TicketRepository ticketRepository;
    private final FlightRepository flightRepository;

    /*
        =========================
        1. SANITIZE INPUT
        =========================
     */

    @Around("execution(* com.example.airline.service.TicketService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {

        Object[] args = joinPoint.getArgs();

        BookTicketRequest request = (BookTicketRequest) args[0];

        String sanitizedName = request.getPassengerName()
                .trim()
                .replaceAll("\\s+", " ")
                .toUpperCase();

        request.setPassengerName(sanitizedName);

        args[0] = request;

        return joinPoint.proceed(args);
    }

    /*
        =========================
        2. BLOCK CANCEL < 24H
        =========================
     */

    @Before("execution(* com.example.airline.service.TicketService.cancelTicket(..)) && args(ticketId)")
    public void validateCancelRule(Long ticketId) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        long hours = Duration.between(
                LocalDateTime.now(),
                flight.getDepartureTime()
        ).toHours();

        if (hours < 24) {
            throw new RuntimeException(
                    "Cannot cancel ticket within 24 hours before departure"
            );
        }
    }

    /*
        =========================
        3. ERROR LOGGING
        =========================
     */

    @AfterThrowing(
            pointcut = "execution(* com.example.airline.service.*.*(..))",
            throwing = "ex"
    )
    public void logError(Exception ex) {

        ErrorLog log = ErrorLog.builder()
                .timestamp(LocalDateTime.now())
                .methodName(ex.getStackTrace()[0].getMethodName())
                .exceptionMessage(ex.getMessage())
                .build();

        errorLogRepository.save(log);
    }
}
