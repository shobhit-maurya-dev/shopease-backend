package com.shopease.service.interfaces;

import com.shopease.dto.response.CartResponse;

public interface CartService {

    CartResponse addToCart(Long productId, int quantity);

    CartResponse getMyCart();

    void removeItem(Long itemId);
}
