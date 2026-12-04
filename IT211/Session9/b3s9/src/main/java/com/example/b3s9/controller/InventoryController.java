package com.example.b3s9.controller;

import com.example.b3s9.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @PostMapping("/update")
    public String updateStock(
            @RequestParam String productId,
            @RequestParam int qty
    ) {

        inventoryService.updateStock(productId, qty);

        return "Cập nhật kho thành công";
    }
}
