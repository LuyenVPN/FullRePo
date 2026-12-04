package com.example.b3s10.controller;

import com.example.b3s10.dto.WarehouseKeeperRequest;
import com.example.b3s10.entity.WarehouseKeeper;
import com.example.b3s10.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/keepers")
@RequiredArgsConstructor
public class WarehouseKeeperController {

    private final InventoryService inventoryService;

    @PostMapping
    public WarehouseKeeper create(
            @RequestBody WarehouseKeeperRequest request
    ) {
        return inventoryService.createKeeper(request);
    }
}
