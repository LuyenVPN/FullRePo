package com.example.miniprojectss13.service;

import com.example.miniprojectss13.exception.BusinessException;
import com.example.miniprojectss13.dto.ReservationRequest;
import com.example.miniprojectss13.dto.ReservationResponse;
import com.example.miniprojectss13.entity.Reservation;
import com.example.miniprojectss13.mapper.ReservationMapper;
import com.example.miniprojectss13.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        log.info("Processing new booking for: {}", request.guestName());

        // Logic check: Ngày Check-out phải sau Check-in
        if (request.checkOutDate().isBefore(request.checkInDate()) ||
                request.checkOutDate().isEqual(request.checkInDate())) {
            throw new BusinessException("Check-out date must be after check-in date!");
        }

        Reservation reservation = reservationMapper.toEntity(request);
        reservation = reservationRepository.save(reservation);

        log.info("Booking confirmed with ID: {}", reservation.getId());
        return reservationMapper.toResponse(reservation);
    }
}
