package com.example.b3s10.service;

import com.example.b3s10.dto.InventoryRequest;
import com.example.b3s10.dto.ProductRequest;
import com.example.b3s10.dto.WarehouseKeeperRequest;
import com.example.b3s10.entity.Product;
import com.example.b3s10.entity.WarehouseKeeper;
import com.example.b3s10.repository.ProductRepository;
import com.example.b3s10.repository.WarehouseKeeperRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final ProductRepository productRepository;

    private final WarehouseKeeperRepository warehouseKeeperRepository;

    public Product createProduct(ProductRequest request) {

        Product product = Product.builder()
                .name(request.getName())
                .quantity(request.getQuantity())
                .sku(request.getSku())
                .build();

        log.info("Khởi tạo sản phẩm SKU: {}", request.getSku());

        return productRepository.save(product);
    }

    public WarehouseKeeper createKeeper(WarehouseKeeperRequest request) {

        WarehouseKeeper keeper = WarehouseKeeper.builder()
                .fullName(request.getFullName())
                .staffCode(request.getStaffCode())
                .build();

        log.info("Khởi tạo nhân viên kho: {}", request.getStaffCode());

        return warehouseKeeperRepository.save(keeper);
    }

    @Transactional
    public void importInventory(InventoryRequest request) {

        warehouseKeeperRepository.findById(request.getKeeperId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Không tìm thấy nhân viên kho!")
                );

        int updated = productRepository.importProduct(
                request.getSku(),
                request.getQuantity()
        );

        if (updated == 0) {
            throw new IllegalArgumentException("Không tìm thấy mã SKU!");
        }

        log.info(
                "Nhập kho thành công SKU: {}, quantity: {}",
                request.getSku(),
                request.getQuantity()
        );
    }

    @Transactional
    public void exportInventory(InventoryRequest request) {

        warehouseKeeperRepository.findById(request.getKeeperId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Không tìm thấy nhân viên kho!")
                );

        Product product = productRepository.findBySku(request.getSku())
                .orElseThrow(() ->
                        new IllegalArgumentException("Không tìm thấy mã SKU!")
                );

        if (product.getQuantity() < request.getQuantity()) {
            throw new IllegalArgumentException(
                    "Số lượng xuất hàng vượt quá tồn kho hiện tại!"
            );
        }

        int updated = productRepository.exportProduct(
                request.getSku(),
                request.getQuantity()
        );

        if (updated == 0) {
            throw new IllegalArgumentException(
                    "Xuất kho thất bại do xung đột dữ liệu!"
            );
        }

        log.info(
                "Xuất kho thành công SKU: {}, quantity: {}",
                request.getSku(),
                request.getQuantity()
        );
    }

    public List<Product> lowStockProducts() {

        List<Product> products =
                productRepository.findByQuantityLessThan(5L);

        log.warn("Phát hiện {} sản phẩm sắp hết hàng", products.size());

        return products;
    }
}
