package com.example.b1s8.repository;


import com.example.b1s8.model.entity.Product;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    @Modifying
    @Transactional
    @Query("""
            update Product p
            set p.quantity = p.quantity + :quantity
            where p.sku = :sku
            """)
    int stockIn(
            @Param("sku") String sku,
            @Param("quantity") Integer quantity
    );

    @Modifying
    @Transactional
    @Query("""
            update Product p
            set p.quantity = p.quantity - :quantity
            where p.sku = :sku
            and p.quantity >= :quantity
            """)
    int stockOut(
            @Param("sku") String sku,
            @Param("quantity") Integer quantity
    );

    @Query("""
            select sum(p.quantity)
            from Product p
            """)
    Long totalQuantity();

    @Query("""
            select sum(p.quantity * p.price)
            from Product p
            """)
    Double totalInventoryValue();
}
