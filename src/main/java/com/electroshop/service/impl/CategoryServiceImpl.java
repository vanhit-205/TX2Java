package com.electroshop.service.impl;

import com.electroshop.dto.request.CategoryRequest;
import com.electroshop.dto.response.CategoryResponse;
import com.electroshop.entity.Category;
import com.electroshop.exception.ConflictException;
import com.electroshop.exception.ResourceNotFoundException;
import com.electroshop.mapper.CategoryMapper;
import com.electroshop.repository.CategoryRepository;
import com.electroshop.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCaseAndActiveTrue(request.getName())) {
            throw new ConflictException("Category name already exists");
        }
        Category category = categoryMapper.toEntity(request);
        category.setActive(true);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        categoryMapper.updateEntity(request, category);
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        category.setActive(false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        return categoryMapper.toResponseList(categoryRepository.findByActiveTrueOrderByNameAsc());
    }
}
