package com.store.service;

import com.store.entity.Category;
import com.store.repository.CategoryRepository;
import com.store.dto.CategoryResponseDTO;
import com.store.dto.CategoryRequestDTO;
import com.store.dto.ProductSummaryDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class CategoryService {
    private final CategoryRepository categoryRepository;
    public CategoryService(CategoryRepository categoryRepository) { this.categoryRepository = categoryRepository; }

    private CategoryResponseDTO convertToDTO(Category category) {
        List<ProductSummaryDTO> products = category.getProducts() == null ? List.of() : category.getProducts().stream()
            .map(p -> new ProductSummaryDTO(p.getId(), p.getName(), p.getSku(), p.getSellingPrice())).toList();
        return new CategoryResponseDTO(category.getId(), category.getName(), category.getDescription(),
            null, null, List.of(), products);
    }

    public CategoryResponseDTO addCategory(CategoryRequestDTO request) {
        Category category = new Category();
        category.setName(request.getName().trim()); category.setDescription(request.getDescription());
        category.setParentCategory(null);
        return convertToDTO(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new com.store.exception.ResourceNotFoundException("Category not found with id: " + id));
        if (category.getProducts() != null && !category.getProducts().isEmpty()) {
            throw new IllegalArgumentException("This category still has products. Move or delete them first.");
        }
        categoryRepository.delete(category);
    }
}
