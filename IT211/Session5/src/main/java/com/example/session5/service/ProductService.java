package com.example.session5.service;

import com.example.session5.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface ProductService {

    List<Product> getAllProducts();

    Page<Product> getProducts(Pageable pageable);

    Product getProductById(Long id);

    Product createProduct(Product product);

    Product updateProduct(Long id, Product product);

    Product patchProduct(Long id, Map<String, Object> updates);

    void deleteProduct(Long id);
}