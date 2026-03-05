package com.shopease.service.interfaces;

import com.shopease.dto.response.OrderResponse;
import com.shopease.model.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder();

    List<OrderResponse> getMyOrders();
    
    OrderResponse cancelOrder(Long orderId);
    
    OrderResponse makePayment(Long orderId);
    
    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);
}