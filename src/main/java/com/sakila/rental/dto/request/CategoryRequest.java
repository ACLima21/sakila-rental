package com.sakila.rental.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotBlank(message = "Category name must not be empty")
    @Size(max = 25, message = "Category name must be at most 25 characters")
    private String name;
}
