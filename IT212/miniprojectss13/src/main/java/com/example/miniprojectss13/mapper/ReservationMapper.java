package com.example.miniprojectss13.mapper;

import com.example.miniprojectss13.dto.ReservationRequest;
import com.example.miniprojectss13.dto.ReservationResponse;
import com.example.miniprojectss13.entity.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReservationMapper {
    @Mapping(target = "status", constant = "CONFIRMED")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Reservation toEntity(ReservationRequest request);

    ReservationResponse toResponse(Reservation entity);
}
