package com.store.controller;

import com.store.dto.CustomerRequestDTO;
import com.store.dto.CustomerResponseDTO;
import com.store.service.CustomerService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // ADMIN: list all customers (customers are created automatically when a sale is made)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<CustomerResponseDTO> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    // ADMIN: edit customer details
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponseDTO updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequestDTO request) {

        return customerService.updateCustomer(id, request);
    }
}
