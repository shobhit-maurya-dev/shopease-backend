package com.shopease.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CartItemResponse {

    private Long itemId;
    private String productName;
    private double price;
    private int quantity;
    private double subtotal;
}
