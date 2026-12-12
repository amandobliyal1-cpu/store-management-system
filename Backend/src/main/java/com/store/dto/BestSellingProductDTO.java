package com.store.dto;

import java.math.BigDecimal;

public class BestSellingProductDTO {

    private Long productId;
    private String productName;
    private Long totalQuantitySold;
    private BigDecimal totalSalesAmount;

    public BestSellingProductDTO(
            Long productId,
            String productName,
            Long totalQuantitySold,
            BigDecimal totalSalesAmount) {

        this.productId = productId;
        this.productName = productName;
        this.totalQuantitySold = totalQuantitySold;
        this.totalSalesAmount = totalSalesAmount;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Long getTotalQuantitySold() {
        return totalQuantitySold;
    }

    public BigDecimal getTotalSalesAmount() {
        return totalSalesAmount;
    }
}