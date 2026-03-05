package com.shopease.dto.request;

import lombok.Data;

import jakarta.validation.constraints.*;

@Data
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    private String name;

    @NotBlank(message = "Description is required")
    private String description;

    @Positive(message = "Price must be greater than 0")
    private double price;

    @Min(value = 0, message = "Stock cannot be negative")
    private int stock;

    @NotBlank(message = "Image URL is required")
    private String imageUrl;

    @NotNull(message = "Category is required")
    private Long categoryId;
}