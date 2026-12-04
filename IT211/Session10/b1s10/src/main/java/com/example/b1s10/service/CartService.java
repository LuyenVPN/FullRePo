package com.example.b1s10.service;

import com.example.b1s10.model.dto.AddCartItemRequest;
import com.example.b1s10.model.entity.CartItem;
import com.example.b1s10.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final CartRepository cartRepository;

    public CartItem addToCart(AddCartItemRequest request) {

        log.info(
                "Nhận request thêm sản phẩm vào giỏ hàng userId={}, productId={}, quantity={}",
                request.getUserId(),
                request.getProductId(),
                request.getQuantity()
        );

        if (request.getProductId().trim().isEmpty()) {

            log.warn(
                    "productId rỗng từ userId={}",
                    request.getUserId()
            );

            throw new IllegalArgumentException("productId không hợp lệ");
        }

        if (request.getQuantity() <= 0) {

            log.warn(
                    "quantity không hợp lệ từ userId={}, quantity={}",
                    request.getUserId(),
                    request.getQuantity()
            );

            throw new IllegalArgumentException("quantity phải lớn hơn 0");
        }

        CartItem cartItem = cartRepository
                .findByUserIdAndProductId(
                        request.getUserId(),
                        request.getProductId()
                )
                .map(existingItem -> {

                    log.info(
                            "Sản phẩm đã tồn tại trong giỏ -> cộng dồn số lượng"
                    );

                    existingItem.setQuantity(
                            existingItem.getQuantity() + request.getQuantity()
                    );

                    return existingItem;
                })
                .orElseGet(() -> {

                    log.info(
                            "Tạo mới sản phẩm trong giỏ hàng"
                    );

                    return CartItem.builder()
                            .userId(request.getUserId())
                            .productId(request.getProductId())
                            .quantity(request.getQuantity())
                            .build();
                });

        CartItem savedItem = cartRepository.save(cartItem);

        log.info(
                "Thêm sản phẩm thành công id={}, userId={}, productId={}, quantity={}",
                savedItem.getId(),
                savedItem.getUserId(),
                savedItem.getProductId(),
                savedItem.getQuantity()
        );

        return savedItem;
    }

    public List<CartItem> getCartByUserId(String userId) {

        log.info(
                "Lấy danh sách giỏ hàng của userId={}",
                userId
        );

        return cartRepository.findByUserId(userId);
    }

    public List<CartItem> getAll() {
        return cartRepository.findAll();
    }

    public CartItem getById(Long id) {
        return cartRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cart item"));
    }

    public CartItem update(Long id, CartItem updatedItem) {

        CartItem existing = getById(id);

        existing.setUserId(updatedItem.getUserId());
        existing.setProductId(updatedItem.getProductId());
        existing.setQuantity(updatedItem.getQuantity());

        log.info("Cập nhật cart item id={}", id);

        return cartRepository.save(existing);
    }

    public void delete(Long id) {

        log.info("Xóa cart item id={}", id);

        cartRepository.deleteById(id);
    }
}
