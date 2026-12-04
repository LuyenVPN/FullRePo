package com.example.b1s10.controller;

import com.example.b1s10.model.dto.AddCartItemRequest;
import com.example.b1s10.model.entity.CartItem;
import com.example.b1s10.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Slf4j
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public CartItem addToCart(
            @Valid @RequestBody AddCartItemRequest request,
            BindingResult bindingResult
    ) {

        if (bindingResult.hasErrors()) {

            log.warn(
                    "Validation thất bại khi thêm sản phẩm vào giỏ"
            );

            throw new IllegalArgumentException(
                    bindingResult.getFieldError().getDefaultMessage()
            );
        }

        return cartService.addToCart(request);
    }

    @GetMapping("/{userId}")
    public List<CartItem> getCartByUserId(
            @PathVariable String userId
    ) {
        return cartService.getCartByUserId(userId);
    }

    @GetMapping
    public List<CartItem> getAll() {
        return cartService.getAll();
    }

    @GetMapping("/item/{id}")
    public CartItem getById(@PathVariable Long id) {
        return cartService.getById(id);
    }

    @PutMapping("/item/{id}")
    public CartItem update(
            @PathVariable Long id,
            @RequestBody CartItem cartItem
    ) {
        return cartService.update(id, cartItem);
    }

    @DeleteMapping("/item/{id}")
    public String delete(@PathVariable Long id) {

        cartService.delete(id);

        return "Xóa thành công";
    }
}
