
package com.store.dto;

import java.math.BigDecimal;

public class SaleReturnItemResponseDTO {

    private Long id;
    private Long saleItemId;
    private Long productId;
    private String productName;
    private String sku;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal gstRate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;

    public SaleReturnItemResponseDTO(
            Long id,
            Long saleItemId,
            Long productId,
            String productName,
            String sku,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal gstRate,
            BigDecimal subtotal,
            BigDecimal taxAmount) {

        this.id = id;
        this.saleItemId = saleItemId;
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.gstRate = gstRate;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
    }

    public Long getId() {
        return id;
    }

    public Long getSaleItemId() {
        return saleItemId;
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
