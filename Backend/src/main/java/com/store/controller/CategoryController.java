
package com.store.controller;

import com.store.dto.CategoryRequestDTO;
import jakarta.validation.Valid;
import com.store.service.CategoryService;
import com.store.dto.ApiResponse;
import com.store.dto.CategoryResponseDTO;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // 1. Create Category
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CategoryResponseDTO> addCategory(
            @Valid @RequestBody CategoryRequestDTO category) {

        CategoryResponseDTO savedCategory =
                categoryService.addCategory(category);

        return new ApiResponse<>(
                "Category created successfully",
                savedCategory
        );
    }

    // 2. Get All Categories
    @GetMapping
    public ApiResponse<List<CategoryResponseDTO>> getAllCategories() {

        List<CategoryResponseDTO> categories =
                categoryService.getAllCategories();

        return new ApiResponse<>(
                "Categories fetched successfully",
                categories
        );
    }

    // 3. Delete Category
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
    }
}
