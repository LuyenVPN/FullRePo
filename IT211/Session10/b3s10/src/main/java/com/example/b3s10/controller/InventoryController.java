package com.example.b3s10.controller;

import com.example.b3s10.dto.InventoryRequest;
import com.example.b3s10.entity.Product;
import com.example.b3s10.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/import")
    public String importInventory(
            @RequestBody InventoryRequest request
    ) {

        inventoryService.importInventory(request);

        return "Nhập kho thành công";
    }

    @PostMapping("/export")
    public String exportInventory(
            @RequestBody InventoryRequest request
    ) {

        inventoryService.exportInventory(request);

        return "Xuất kho thành công";
    }

    @GetMapping("/low-stock")
    public List<Product> lowStock() {
        return inventoryService.lowStockProducts();
    }
}
