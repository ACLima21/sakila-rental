package com.sakila.rental.mapper;

import com.sakila.rental.dto.response.CategoryResponse;
import com.sakila.rental.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getCategoryId(), category.getName());
    }
}
