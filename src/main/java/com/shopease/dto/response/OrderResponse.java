package com.shopease.dto.response;

import com.shopease.model.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {

    private Long orderId;
    private double totalAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;

    private List<OrderItemResponse> items;
}