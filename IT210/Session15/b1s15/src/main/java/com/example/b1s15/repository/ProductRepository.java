package com.example.b1s15.repository;

import com.example.b1s15.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryContainingAndPriceLessThanEqualAndStockQuantityGreaterThan(
            String category, Double maxPrice, Integer stockQuantity
    );
}