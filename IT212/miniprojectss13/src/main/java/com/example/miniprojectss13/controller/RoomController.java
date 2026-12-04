package com.example.miniprojectss13.controller;

import com.example.miniprojectss13.response.ApiResponse;
import com.example.miniprojectss13.dto.RoomRequest;
import com.example.miniprojectss13.dto.RoomResponse;
import com.example.miniprojectss13.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
@Tag(name = "Room Management", description = "APIs for managing hotel rooms")
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    @Operation(summary = "Create a new room")
    public ApiResponse<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request) {
        RoomResponse response = roomService.createRoom(request);
        return ApiResponse.success(response);
    }
}
