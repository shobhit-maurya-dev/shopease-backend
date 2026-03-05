package com.shopease.controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopease.dto.response.OrderResponse;
import com.shopease.service.interfaces.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final OrderService orderService;

    @PostMapping("/pay/{orderId}")
    public OrderResponse pay(@PathVariable Long orderId) {
        return orderService.makePayment(orderId);
    }
}