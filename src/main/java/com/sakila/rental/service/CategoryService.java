package com.sakila.rental.service;

import com.sakila.rental.dto.request.CategoryRequest;
import com.sakila.rental.dto.response.CategoryResponse;
import com.sakila.rental.entity.Category;
import com.sakila.rental.exception.DuplicateResourceException;
import com.sakila.rental.exception.ResourceInUseException;
import com.sakila.rental.exception.ResourceNotFoundException;
import com.sakila.rental.mapper.CategoryMapper;
import com.sakila.rental.repository.CategoryRepository;
import com.sakila.rental.repository.FilmCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final FilmCategoryRepository filmCategoryRepository;
    private final CategoryMapper categoryMapper;

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream()
                .map(categoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category with id " + id + " not found"));
        return categoryMapper.toResponse(category);
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("A category named '" + request.getName() + "' already exists");
        }
        Category category = new Category();
        category.setName(request.getName());
        category.setLastUpdate(LocalDateTime.now());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategory(Integer id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category with id " + id + " not found"));

        if (!category.getName().equalsIgnoreCase(request.getName())
                && categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("A category named '" + request.getName() + "' already exists");
        }

        category.setName(request.getName());
        category.setLastUpdate(LocalDateTime.now());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    /**
     * Refuses deletion (with a controlled 409 message) when the category
     * still has films associated with it, rather than letting a raw
     * foreign key violation reach the client. This is backed at the
     * database level by film_category.category_id having ON DELETE
     * RESTRICT, as a safety net.
     */
    @Transactional
    public void deleteCategory(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category with id " + id + " not found"));

        long filmCount = filmCategoryRepository.countByCategoryCategoryId(id);
        if (filmCount > 0) {
            throw new ResourceInUseException(
                    "Cannot delete category '" + category.getName() + "' because it is associated with "
                            + filmCount + " film(s). Reassign or remove those films first.");
        }
        categoryRepository.delete(category);
    }
}
