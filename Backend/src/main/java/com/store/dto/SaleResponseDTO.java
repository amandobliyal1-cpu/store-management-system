
package com.store.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.store.enums.SaleStatus;

public class SaleResponseDTO {

    private Long id;
    private LocalDateTime saleDate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private SaleStatus status;
    private LocalDateTime voidedAt;
    private Long voidedByUserId;

    // NEW: Customer information
    private Long customerId;
    private String customerName;
    private String customerPhone;

    private List<SaleItemResponseDTO> items;

    public SaleResponseDTO(
            Long id,
            LocalDateTime saleDate,
            BigDecimal subtotal,
            BigDecimal taxAmount,
            BigDecimal totalAmount,
            String paymentMethod,
            SaleStatus status,
            LocalDateTime voidedAt,
            Long voidedByUserId,

            Long customerId,       // NEW
            String customerName,   // NEW
            String customerPhone,  // NEW

            List<SaleItemResponseDTO> items) {

        this.id = id;
        this.saleDate = saleDate;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.voidedAt = voidedAt;
        this.voidedByUserId = voidedByUserId;

        this.customerId = customerId;       // NEW
        this.customerName = customerName;   // NEW
        this.customerPhone = customerPhone; // NEW

        this.items = items;
    }

    public String getInvoiceNumber() {
        return String.format("INV-%d-%03d", saleDate.getYear(), id);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getPaymentMethod() { return paymentMethod; }

    public SaleStatus getStatus() {
        return status;
    }

    public LocalDateTime getVoidedAt() { return voidedAt; }
    public Long getVoidedByUserId() { return voidedByUserId; }

    // NEW: Customer getters
    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public List<SaleItemResponseDTO> getItems() {
        return items;
    }
}
