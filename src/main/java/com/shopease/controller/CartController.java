package com.shopease.controller;

import com.shopease.dto.response.CartResponse;
import com.shopease.service.interfaces.CartService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add/{productId}")
    public CartResponse addToCart(
            @PathVariable Long productId,
            @RequestParam int quantity) {

        return cartService.addToCart(productId, quantity);
    }

    @GetMapping("/my")
    public CartResponse getMyCart() {
        return cartService.getMyCart();
    }

    @DeleteMapping("/remove/{itemId}")
    public void removeItem(@PathVariable Long itemId) {
        cartService.removeItem(itemId);
    }
}
