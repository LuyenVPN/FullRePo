package com.example.b3s18.service;

import com.example.b3s18.entity.Product;
import com.example.b3s18.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product create(Product product) {

        System.out.println("Thêm sản phẩm");

        return productRepository.save(product);
    }

    public Product update(Long id, Product product) {

        Product oldProduct =
                productRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Không tìm thấy sản phẩm"));

        oldProduct.setName(product.getName());
        oldProduct.setDescription(product.getDescription());
        oldProduct.setPrice(product.getPrice());
        oldProduct.setSize(product.getSize());
        oldProduct.setToppings(product.getToppings());

        System.out.println("Cập nhật sản phẩm");

        return productRepository.save(oldProduct);
    }

    public void delete(Long id) {

        Product product =
                productRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Không tìm thấy sản phẩm"));

        productRepository.delete(product);

        System.out.println("Xóa sản phẩm");
    }
}
