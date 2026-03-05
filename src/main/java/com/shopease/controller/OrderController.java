package com.shopease.controller;

import com.shopease.dto.response.OrderResponse;
import com.shopease.model.OrderStatus;
import com.shopease.service.interfaces.OrderService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ✅ checkout
    @PostMapping("/place")
    public OrderResponse placeOrder() {
        return orderService.placeOrder();
    }

    // ✅ my orders
    @GetMapping("/my")
    public List<OrderResponse> myOrders() {
        return orderService.getMyOrders();
    }
    
    @PutMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(@PathVariable Long orderId) {
        return orderService.cancelOrder(orderId);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/status/{orderId}")
    public OrderResponse updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {

        return orderService.updateOrderStatus(orderId, status);
    }
}