package com.example.b3s10.dto;

import lombok.Data;

@Data
public class InventoryRequest {

    private String sku;

    private Long quantity;

    private Long keeperId;
}