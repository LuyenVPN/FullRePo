package com.example.session5.service.impl;


import com.example.session5.entity.Product;
import com.example.session5.exception.ResourceNotFoundException;
import com.example.session5.repository.ProductRepository;
import com.example.session5.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor

public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public java.util.List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Page<Product> getProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    @Override
    public Product getProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("không tìm thấy product với id = " + id));
    }

    @Override
    public Product createProduct(Product product) {

        product.setId(null);

        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(Long id, Product product) {

        Product existingProduct = getProductById(id);

        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());

        return productRepository.save(existingProduct);
    }

    @Override
    public Product patchProduct(Long id, Map<String, Object> updates) {

        Product existingProduct = getProductById(id);

        if (updates.containsKey("name")) {
            existingProduct.setName((String) updates.get("name"));
        }

        if (updates.containsKey("price")) {
            existingProduct.setPrice(
                    Double.parseDouble(updates.get("price").toString())
            );
        }

        return productRepository.save(existingProduct);
    }

    @Override
    public void deleteProduct(Long id) {

        Product existingProduct = getProductById(id);

        productRepository.delete(existingProduct);
    }
}
