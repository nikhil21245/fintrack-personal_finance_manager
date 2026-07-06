package com.fintrack.transactionservice.service;

import com.fintrack.transactionservice.dto.request.CategoryRequest;
import com.fintrack.transactionservice.dto.response.CategoryResponse;
import com.fintrack.transactionservice.entity.Category;
import com.fintrack.transactionservice.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryResponse create(CategoryRequest request) {
        Category category = Category.builder()
                .name(request.getName())
                .type(request.getType())
                .iconCode(request.getIconCode())
                .build();
        return toResponse(categoryRepository.save(category));
    }

    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll()
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        category.setName(request.getName());
        category.setType(request.getType());
        category.setIconCode(request.getIconCode());
        return toResponse(categoryRepository.save(category));
    }

    public void delete(Long id) {
        categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        categoryRepository.deleteById(id);
    }

    public CategoryResponse toResponse(Category c) {
        return CategoryResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .type(c.getType().name())
                .iconCode(c.getIconCode())
                .build();
    }
}