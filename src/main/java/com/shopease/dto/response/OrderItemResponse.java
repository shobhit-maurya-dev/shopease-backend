package com.shopease.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderItemResponse {

    private String productName;
    private int quantity;
    private double price;
    private double subtotal;
}