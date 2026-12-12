
package com.store.dto;

import java.math.BigDecimal;

public class ProductSummaryDTO {

    private Long id;
    private String name;
    private String sku;
    private BigDecimal sellingPrice;

    public ProductSummaryDTO(
            Long id,
            String name,
            String sku,
            BigDecimal sellingPrice) {

        this.id = id;
        this.name = name;
        this.sku = sku;
        this.sellingPrice = sellingPrice;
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

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }
}
