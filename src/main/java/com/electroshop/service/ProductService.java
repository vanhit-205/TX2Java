package com.electroshop.service;

import com.electroshop.dto.request.ProductRequest;
import com.electroshop.dto.response.PageResponse;
import com.electroshop.dto.response.ProductResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    ProductResponse create(ProductRequest request, List<MultipartFile> images);

    ProductResponse update(Long id, ProductRequest request, List<MultipartFile> images);

    void delete(Long id);

    PageResponse<ProductResponse> getProducts(Pageable pageable);

    PageResponse<ProductResponse> search(String keyword, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    ProductResponse getById(Long id);
}
