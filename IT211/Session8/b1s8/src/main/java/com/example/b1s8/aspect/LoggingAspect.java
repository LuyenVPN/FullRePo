package com.example.b1s8.aspect;

import com.example.b1s8.model.entity.InventoryLog;
import com.example.b1s8.repository.InventoryLogRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class LoggingAspect {

    private final InventoryLogRepository inventoryLogRepository;

    @AfterReturning("""
            execution(* com.example.b1s8.service.ProductService.stockIn(..))
            && args(sku, quantity, username, role)
            """)
    public void logStockIn(
            String sku,
            Integer quantity,
            String username,
            String role
    ) {

        InventoryLog log = InventoryLog.builder()
                .timestamp(LocalDateTime.now())
                .username(username)
                .action("STOCK_IN")
                .detail(
                        "[" + LocalDateTime.now() + "] - User: "
                                + username
                                + " performed STOCK_IN successfully. Quantity changed: "
                                + quantity
                )
                .build();

        inventoryLogRepository.save(log);
    }

    @AfterReturning("""
            execution(* com.example.logistics.service.ProductService.stockOut(..))
            && args(sku, quantity, username, role)
            """)
    public void logStockOut(
            String sku,
            Integer quantity,
            String username,
            String role
    ) {

        InventoryLog log = InventoryLog.builder()
                .timestamp(LocalDateTime.now())
                .username(username)
                .action("STOCK_OUT")
                .detail(
                        "[" + LocalDateTime.now() + "] - User: "
                                + username
                                + " performed STOCK_OUT successfully. Quantity changed: "
                                + quantity
                )
                .build();

        inventoryLogRepository.save(log);
    }
}