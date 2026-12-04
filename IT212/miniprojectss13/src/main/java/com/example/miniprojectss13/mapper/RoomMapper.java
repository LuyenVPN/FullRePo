package com.example.miniprojectss13.mapper;

import com.example.miniprojectss13.dto.RoomRequest;
import com.example.miniprojectss13.dto.RoomResponse;
import com.example.miniprojectss13.entity.Room;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RoomMapper {
    Room toEntity(RoomRequest request);
    RoomResponse toResponse(Room entity);
}