package com.shopease.service.interfaces;

import com.shopease.dto.request.ProductRequest;
import com.shopease.dto.response.ProductResponse;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    ProductResponse addProduct(ProductRequest request);

    Page<ProductResponse> getAllProducts(Pageable pageable);
    
    Page<ProductResponse> searchProducts(String keyword, Pageable pageable);

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);
}
