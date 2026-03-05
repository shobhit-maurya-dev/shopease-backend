package com.shopease.service.impl;

import com.shopease.dto.response.*;
import com.shopease.exception.ResourceNotFoundException;
import com.shopease.model.*;
import com.shopease.repository.*;
import com.shopease.service.interfaces.CartService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // 🔹 get logged user
    private User getLoggedUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public CartResponse addToCart(Long productId, int quantity) {

        User user = getLoggedUser();

        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() ->
                        cartRepository.save(
                                Cart.builder().user(user).build()
                        ));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        // ✅ CHECK IF PRODUCT ALREADY EXISTS
        CartItem item = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElse(null);

        if (item != null) {
            // ✅ increase quantity
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            // ✅ create new item
            item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(quantity)
                    .build();

           
        }

        cartItemRepository.save(item);

        return getMyCart();
    }


    @Override
    public CartResponse getMyCart() {

        User user = getLoggedUser();

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Cart empty"));

        double total = cart.getItems()
                .stream()
                .mapToDouble(i -> i.getProduct().getPrice() * i.getQuantity())
                .sum();

        return CartResponse.builder()
                .cartId(cart.getId())
                .items(cart.getItems().stream()
                        .map(i -> CartItemResponse.builder()
                                .itemId(i.getId())
                                .productName(i.getProduct().getName())
                                .price(i.getProduct().getPrice())
                                .quantity(i.getQuantity())
                                .subtotal(i.getProduct().getPrice() * i.getQuantity())
                                .build())
                        .collect(Collectors.toList()))
                .totalPrice(total)
                .build();
    }

    @Override
    public void removeItem(Long itemId) {

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        cartItemRepository.delete(item);
    }
}
