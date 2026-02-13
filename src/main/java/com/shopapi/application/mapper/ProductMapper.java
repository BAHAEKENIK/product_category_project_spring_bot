package com.shopapi.application.mapper;

import com.shopapi.application.dto.ProductRequest;
import com.shopapi.application.dto.ProductResponse;
import com.shopapi.domain.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "category", ignore = true)
    Product toEntity(ProductRequest request);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    ProductResponse toResponse(Product entity);

    @Mapping(target = "category", ignore = true)
    void updateEntity(ProductRequest request, @MappingTarget Product entity);
}
