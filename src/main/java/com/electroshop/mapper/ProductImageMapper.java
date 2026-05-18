package com.electroshop.mapper;

import com.electroshop.dto.response.ProductImageResponse;
import com.electroshop.entity.ProductImage;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductImageMapper {
    ProductImageResponse toResponse(ProductImage image);
}
