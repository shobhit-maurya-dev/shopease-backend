package com.shopease.service.interfaces;

import com.shopease.dto.request.CategoryRequest;
import com.shopease.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {

    CategoryResponse addCategory(CategoryRequest request);

    List<CategoryResponse> getAllCategories();

    CategoryResponse getCategoryById(Long id);

    CategoryResponse updateCategory(Long id, CategoryRequest request);

    String deleteCategory(Long id);
}