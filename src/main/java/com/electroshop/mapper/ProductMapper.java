package com.electroshop.mapper;

import com.electroshop.dto.response.ProductResponse;
import com.electroshop.entity.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class, ProductImageMapper.class})
public interface ProductMapper {
    ProductResponse toResponse(Product product);
}
