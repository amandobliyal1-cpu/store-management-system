
package com.store.controller;

import com.store.dto.SaleRequestDTO;
import com.store.dto.SaleResponseDTO;
import com.store.service.SaleService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    // All roles can create sales
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    public SaleResponseDTO createSale(
            @Valid @RequestBody SaleRequestDTO request) {

        return saleService.createSale(request);
    }


    // All roles can access this endpoint.
    // Service restricts CASHIER to their own sales.
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    public List<SaleResponseDTO> getAllSales() {

        return saleService.getAllSales();
    }

    // Only ADMIN can view full customer purchase history
    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<SaleResponseDTO> getSalesByCustomerId(
            @PathVariable Long customerId) {

        return saleService.getSalesByCustomerId(customerId);
    }
}
