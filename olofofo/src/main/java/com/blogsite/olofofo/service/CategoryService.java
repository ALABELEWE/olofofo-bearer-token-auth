package com.blogsite.olofofo.service;


import com.blogsite.olofofo.payload.CategoryDTO;
import com.blogsite.olofofo.payload.CategoryResponse;
import jakarta.validation.Valid;

import java.util.UUID;


public interface CategoryService {
    CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    CategoryDTO createCategory(@Valid CategoryDTO categoryDTO);

    CategoryDTO getCategoryById(UUID categoryId);

    CategoryDTO updateCategory(UUID categoryId, CategoryDTO categoryDTO);

    CategoryDTO deleteCategory(UUID categoryId);
}
