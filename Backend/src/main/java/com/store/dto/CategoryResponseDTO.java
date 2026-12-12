package com.store.dto;

import java.util.List;

public class CategoryResponseDTO {
    private Long id;
    private String name;
    private String description;
    private Long parentCategoryId;
    private String parentCategoryName;
    private List<CategoryResponseDTO> subcategories;
    private List<ProductSummaryDTO> products;

    public CategoryResponseDTO(Long id, String name, String description, Long parentCategoryId,
            String parentCategoryName, List<CategoryResponseDTO> subcategories, List<ProductSummaryDTO> products) {
        this.id = id; this.name = name; this.description = description;
        this.parentCategoryId = parentCategoryId; this.parentCategoryName = parentCategoryName;
        this.subcategories = subcategories; this.products = products;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Long getParentCategoryId() { return parentCategoryId; }
    public String getParentCategoryName() { return parentCategoryName; }
    public List<CategoryResponseDTO> getSubcategories() { return subcategories; }
    public List<ProductSummaryDTO> getProducts() { return products; }
}
