
package com.store.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class SaleReturnRequestDTO {

    @NotBlank(message = "Return reason is required")
    @Size(max = 100, message = "Return reason is too long")
    private String returnReason;

    @Size(max = 500, message = "Return description cannot exceed 500 characters")
    private String returnDescription;

    @NotNull(message = "Sale ID is required")
    private Long saleId;

    @NotEmpty(message = "At least one return item is required")
    @Valid
    private List<SaleReturnItemRequestDTO> items;

    public Long getSaleId() {
        return saleId;
    }

    public void setSaleId(Long saleId) {
        this.saleId = saleId;
    }

    public List<SaleReturnItemRequestDTO> getItems() {
        return items;
    }

    public void setItems(List<SaleReturnItemRequestDTO> items) {
        this.items = items;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public String getReturnDescription() {
        return returnDescription;
    }

    public void setReturnDescription(String returnDescription) {
        this.returnDescription = returnDescription;
    }
}
