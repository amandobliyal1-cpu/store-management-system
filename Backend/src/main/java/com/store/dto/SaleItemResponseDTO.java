
package com.store.dto;

import java.math.BigDecimal;

public class SaleItemResponseDTO {

    private Long id;
    private Long productId;
    private String productName;
    private String sku;
    private Integer quantity;

    // Original registered selling price
    private BigDecimal originalUnitPrice;

    // Discount details
    private BigDecimal discountPercentage;
    private BigDecimal discountAmount;
    private Boolean festivalPromotion;

    // Actual selling price after discount
    private BigDecimal unitPrice;

    private BigDecimal gstRate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;

    public SaleItemResponseDTO(
            Long id,
            Long productId,
            String productName,
            String sku,
            Integer quantity,
            BigDecimal originalUnitPrice,
            BigDecimal discountPercentage,
            BigDecimal discountAmount,
            Boolean festivalPromotion,
            BigDecimal unitPrice,
            BigDecimal gstRate,
            BigDecimal subtotal,
            BigDecimal taxAmount) {

        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.quantity = quantity;
        this.originalUnitPrice = originalUnitPrice;
        this.discountPercentage = discountPercentage;
        this.discountAmount = discountAmount;
        this.festivalPromotion = festivalPromotion;
        this.unitPrice = unitPrice;
        this.gstRate = gstRate;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getSku() {
        return sku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getOriginalUnitPrice() {
        return originalUnitPrice;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public Boolean getFestivalPromotion() { return festivalPromotion; }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getGstRate() {
        return gstRate;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }
}
