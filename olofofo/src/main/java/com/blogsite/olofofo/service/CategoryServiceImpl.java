package com.blogsite.olofofo.service;

import com.blogsite.olofofo.exception.APIException;
import com.blogsite.olofofo.exception.ResourceNotFoundException;
import com.blogsite.olofofo.model.Category;
import com.blogsite.olofofo.payload.CategoryDTO;
import com.blogsite.olofofo.payload.CategoryResponse;
import com.blogsite.olofofo.repository.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.UUID;

@Service
public class CategoryServiceImpl implements  CategoryService {


    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Category> page = categoryRepository.findAll(pageable);

        List<Category>  categories = page.getContent();
        if (categories.isEmpty()) {
            throw new APIException("Empty Category List");
        }

        List<CategoryDTO> categoriesDTO = categories.stream()
                .map(category -> modelMapper.map(category, CategoryDTO.class))
                .toList();

        CategoryResponse categoryResponse = new CategoryResponse();

        categoryResponse.setContent(categoriesDTO);
        categoryResponse.setPageNumber(page.getNumber());
        categoryResponse.setPageSize(page.getSize());
        categoryResponse.setTotalPages(page.getTotalPages());
        categoryResponse.setTotalElements(page.getTotalElements());
        categoryResponse.setLastPage(page.isLast());
        return categoryResponse;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category = modelMapper.map(categoryDTO, Category.class);
        Category newCategory  = categoryRepository.findByDescription(category.getDescription());
        if (newCategory != null) {
            throw new APIException("Category already exists");
        }
        Category savedCategory = categoryRepository.save(category);
        return modelMapper.map(savedCategory, CategoryDTO.class);
    }

    @Override
    public CategoryDTO getCategoryById(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new APIException("Category Not Found"));
        return modelMapper.map(category, CategoryDTO.class);
    }

    @Override
    @Transactional
    public CategoryDTO updateCategory(UUID categoryId, CategoryDTO categoryDTO) {

        //Get the existing category
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "Category", categoryId));

        category.setDescription(categoryDTO.getDescription()); //Update the new one
        Category updatedCategory = categoryRepository.save(category); // Save the updated version
        return modelMapper.map(updatedCategory, CategoryDTO.class); //convert the updated category to CategoryDTO and return
    }

    @Override
    public CategoryDTO deleteCategory(UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "Category", categoryId));

        categoryRepository.delete(category);
        return modelMapper.map(category, CategoryDTO.class);
    }


}
