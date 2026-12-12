package com.store.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReturnableSaleItemDTO {
    private Long saleId;
    private Long saleItemId;
    private String invoiceNumber;
    private String productName;
    private String sku;
    private LocalDateTime saleDate;
    private String customerName;
    private Integer soldQuantity;
    private Integer returnedQuantity;
    private Integer remainingQuantity;
    private BigDecimal unitPrice;
    private BigDecimal gstRate;

    public ReturnableSaleItemDTO(Long saleId, Long saleItemId, LocalDateTime saleDate, String customerName, Integer soldQuantity, Integer returnedQuantity, Integer remainingQuantity, BigDecimal unitPrice, BigDecimal gstRate) {
        this.saleId = saleId; this.saleItemId = saleItemId; this.saleDate = saleDate; this.customerName = customerName;
        this.soldQuantity = soldQuantity; this.returnedQuantity = returnedQuantity; this.remainingQuantity = remainingQuantity;
        this.unitPrice = unitPrice; this.gstRate = gstRate;
    }
    public Long getSaleId() { return saleId; }
    public Long getSaleItemId() { return saleItemId; }
    public LocalDateTime getSaleDate() { return saleDate; }
    public String getCustomerName() { return customerName; }
    public Integer getSoldQuantity() { return soldQuantity; }
    public Integer getReturnedQuantity() { return returnedQuantity; }
    public Integer getRemainingQuantity() { return remainingQuantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getGstRate() { return gstRate; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
}
