package org.my.expensetrackerapi.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.my.expensetrackerapi.dto.category.CategoryRequest;
import org.my.expensetrackerapi.dto.category.CategoryResponse;
import org.my.expensetrackerapi.entity.Category;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CategoryMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "records", ignore = true)
    @Mapping(target = "name", expression = "java(request.name().trim())")
    Category toEntity(CategoryRequest request);

    @Mapping(target = "userId", source = "user.id")
    CategoryResponse toResponse(Category category);
}