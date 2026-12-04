package com.example.miniprojectss13.repository;

import com.example.miniprojectss13.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}
