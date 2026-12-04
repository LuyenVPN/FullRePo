package com.example.miniprojectss13.service;

import com.example.miniprojectss13.exception.BusinessException;
import com.example.miniprojectss13.dto.RoomRequest;
import com.example.miniprojectss13.dto.RoomResponse;
import com.example.miniprojectss13.entity.Room;
import com.example.miniprojectss13.mapper.RoomMapper;
import com.example.miniprojectss13.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomMapper roomMapper;

    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        log.info("Creating new room: {}", request.roomNumber());
        if (roomRepository.existsByRoomNumber(request.roomNumber())) {
            throw new BusinessException("Room number already exists!");
        }
        Room room = roomMapper.toEntity(request);
        Room savedRoom = roomRepository.save(room);
        return roomMapper.toResponse(savedRoom);
    }
}
