
package com.store.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;

public class ProductRequestDTO {

    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    @NotNull(message = "Selling price is required")
    @Positive(message = "Selling price must be positive")
    @Digits(integer = 8, fraction = 2, message = "Selling price supports up to 8 integer and 2 decimal digits")
    private BigDecimal sellingPrice;

    @NotNull(message = "Cost price is required")
    @Positive(message = "Cost price must be positive")
    @Digits(integer = 8, fraction = 2, message = "Cost price supports up to 8 integer and 2 decimal digits")
    private BigDecimal costPrice;

    @NotNull(message = "GST rate is required")
    @DecimalMin(value = "0.0", message = "GST cannot be negative")
    @DecimalMax(value = "100.0", message = "GST cannot exceed 100")
    private BigDecimal gstRate;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    public BigDecimal getGstRate() {
        return gstRate;
    }

    public void setGstRate(BigDecimal gstRate) {
        this.gstRate = gstRate;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
