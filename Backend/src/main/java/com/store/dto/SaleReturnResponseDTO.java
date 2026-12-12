
package com.store.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.store.enums.ReturnStatus;

public class SaleReturnResponseDTO {

    private String invoiceNumber;
    private String returnReason;
    private String returnDescription;

    private Long id;
    private Long saleId;
    private LocalDateTime returnDate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalRefund;
    private ReturnStatus status;
    private Long requestedByUserId;
    private List<SaleReturnItemResponseDTO> items;

    public SaleReturnResponseDTO(
            Long id,
            Long saleId,
            LocalDateTime returnDate,
            BigDecimal subtotal,
            BigDecimal taxAmount,
            BigDecimal totalRefund,
            ReturnStatus status,
            Long requestedByUserId,
            List<SaleReturnItemResponseDTO> items) {

        this.id = id;
        this.saleId = saleId;
        this.returnDate = returnDate;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.totalRefund = totalRefund;
        this.status = status;
        this.requestedByUserId = requestedByUserId;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public Long getSaleId() {
        return saleId;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public BigDecimal getTotalRefund() {
        return totalRefund;
    }

    public ReturnStatus getStatus() {
        return status;
    }

    public Long getRequestedByUserId() {
        return requestedByUserId;
    }

    public List<SaleReturnItemResponseDTO> getItems() {
        return items;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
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
