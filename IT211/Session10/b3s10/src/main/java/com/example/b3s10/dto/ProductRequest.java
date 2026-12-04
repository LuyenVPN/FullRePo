package com.example.b3s10.dto;

import lombok.Data;

@Data
public class ProductRequest {

    private String name;

    private Long quantity;

    private String sku;
}
