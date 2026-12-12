
package com.store.controller;

import com.store.dto.SaleReturnRequestDTO;
import com.store.dto.SaleReturnResponseDTO;
import com.store.service.SaleReturnService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/sales-returns")
public class SaleReturnController {

    private final SaleReturnService saleReturnService;

    public SaleReturnController(SaleReturnService saleReturnService) {
        this.saleReturnService = saleReturnService;
    }

    @GetMapping("/invoice/{invoiceNumber}/returnable-items")
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    public List<com.store.dto.ReturnableSaleItemDTO> getReturnableItemsByInvoice(
            @PathVariable String invoiceNumber) {
        return saleReturnService.getReturnableItemsByInvoice(invoiceNumber);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @ResponseStatus(HttpStatus.CREATED)
    public SaleReturnResponseDTO createSaleReturn(
            @Valid @RequestBody SaleReturnRequestDTO request) {
        return saleReturnService.createSaleReturn(request);
    }

    @GetMapping("/my-requests")
    @PreAuthorize("hasRole('CASHIER')")
    public List<SaleReturnResponseDTO> getMySaleReturnRequests() {
        return saleReturnService.getMySaleReturnRequests();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<SaleReturnResponseDTO> getAllSaleReturns() {
        return saleReturnService.getAllSaleReturns();
    }
}
