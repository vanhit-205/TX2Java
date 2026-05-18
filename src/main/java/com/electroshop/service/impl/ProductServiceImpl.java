package com.electroshop.service.impl;

import com.electroshop.dto.request.ProductRequest;
import com.electroshop.dto.response.PageResponse;
import com.electroshop.dto.response.ProductResponse;
import com.electroshop.entity.Category;
import com.electroshop.entity.Product;
import com.electroshop.entity.ProductImage;
import com.electroshop.exception.BadRequestException;
import com.electroshop.exception.ResourceNotFoundException;
import com.electroshop.mapper.ProductMapper;
import com.electroshop.repository.CategoryRepository;
import com.electroshop.repository.ProductRepository;
import com.electroshop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request, List<MultipartFile> images) {
        Product product = new Product();
        applyRequest(product, request);
        addImages(product, images);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request, List<MultipartFile> images) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        applyRequest(product, request);
        if (images != null && images.stream().anyMatch(file -> !file.isEmpty())) {
            product.getImages().clear();
            addImages(product, images);
        }
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        product.setActive(false);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProducts(Pageable pageable) {
        return PageResponse.from(productRepository.findByActiveTrue(pageable).map(productMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String keyword, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        return PageResponse.from(productRepository.search(normalizedKeyword, categoryId, minPrice, maxPrice, pageable).map(productMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return productMapper.toResponse(productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found")));
    }

    private void applyRequest(Product product, ProductRequest request) {
        Category category = categoryRepository.findByIdAndActiveTrue(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setCategory(category);
        product.setActive(true);
    }

    private void addImages(Product product, List<MultipartFile> images) {
        if (images == null || images.isEmpty()) {
            return;
        }
        images.stream()
                .filter(file -> !file.isEmpty())
                .map(this::storeImage)
                .forEach(image -> {
                    image.setProduct(product);
                    product.getImages().add(image);
                });
    }

    private ProductImage storeImage(MultipartFile file) {
        try {
            Path uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadRoot);
            String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "image" : file.getOriginalFilename());
            String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
            String storedName = UUID.randomUUID() + "-" + safeName;
            Files.copy(file.getInputStream(), uploadRoot.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);

            ProductImage image = new ProductImage();
            image.setFileName(storedName);
            image.setImageUrl("/uploads/" + storedName);
            return image;
        } catch (IOException ex) {
            throw new BadRequestException("Could not store image: " + ex.getMessage());
        }
    }
}
