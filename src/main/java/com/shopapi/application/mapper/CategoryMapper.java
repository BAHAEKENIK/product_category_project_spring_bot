package com.shopapi.application.mapper;

import com.shopapi.application.dto.CategoryRequest;
import com.shopapi.application.dto.CategoryResponse;
import com.shopapi.domain.model.Category;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    Category toEntity(CategoryRequest request);

    CategoryResponse toResponse(Category entity);

    void updateEntity(CategoryRequest request, @MappingTarget Category entity);
}
