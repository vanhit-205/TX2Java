package com.electroshop.service;

import com.electroshop.dto.request.CategoryRequest;
import com.electroshop.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);

    void delete(Long id);

    List<CategoryResponse> getActiveCategories();
}
