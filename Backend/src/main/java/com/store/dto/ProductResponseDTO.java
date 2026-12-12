
package com.store.dto;

import java.math.BigDecimal;

public class ProductResponseDTO {

    private Long id;
    private String name;
    private String sku;
    private String description;

    private BigDecimal sellingPrice;
    private BigDecimal costPrice;
    private BigDecimal gstRate;

    private Long categoryId;
    private String categoryName;
    private Long parentCategoryId;
    private String parentCategoryName;

    public ProductResponseDTO(
            Long id,
            String name,
            String sku,
            String description,
            BigDecimal sellingPrice,
            BigDecimal costPrice,
            BigDecimal gstRate,
            Long categoryId,
            String categoryName, Long parentCategoryId, String parentCategoryName) {

        this.id = id;
        this.name = name;
        this.sku = sku;
        this.description = description;
        this.sellingPrice = sellingPrice;
        this.costPrice = costPrice;
        this.gstRate = gstRate;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.parentCategoryId = parentCategoryId;
        this.parentCategoryName = parentCategoryName;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSku() {
        return sku;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public BigDecimal getGstRate() {
        return gstRate;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() { return categoryName; }
    public Long getParentCategoryId() { return parentCategoryId; }
    public String getParentCategoryName() { return parentCategoryName; }
}
