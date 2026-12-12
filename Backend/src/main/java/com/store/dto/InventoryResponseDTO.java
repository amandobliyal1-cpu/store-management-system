
package com.store.dto;

public class InventoryResponseDTO {

    private Long id;
    private Integer quantity;
    private Integer reorderLevel;
    private Long productId;
    private String productName;
    private String sku;

    public InventoryResponseDTO(
            Long id,
            Integer quantity,
            Integer reorderLevel,
            Long productId,
            String productName,
            String sku) {

        this.id = id;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
    }

    public Long getId() {
        return id;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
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
}
