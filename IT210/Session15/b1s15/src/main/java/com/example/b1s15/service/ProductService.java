package com.example.b1s15.service;

import com.example.b1s15.model.Product;
import com.example.b1s15.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<Product> filter(String category, Double maxPrice) {
        return productRepository
                .findByCategoryContainingAndPriceLessThanEqualAndStockQuantityGreaterThan(
                        category, maxPrice, 0
                );
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }
}