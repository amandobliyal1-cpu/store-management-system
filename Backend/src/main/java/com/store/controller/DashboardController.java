package com.store.controller;

import com.store.dto.BestSellingProductDTO;
import com.store.dto.DashboardResponseDTO;
import com.store.service.DashboardService;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // GET dashboard summary
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public DashboardResponseDTO getDashboardSummary() {
        return dashboardService.getDashboardSummary();
    }

    // GET best-selling products
    @GetMapping("/best-selling-products")
    @PreAuthorize("hasRole('ADMIN')")
    public List<BestSellingProductDTO> getBestSellingProducts() {
        return dashboardService.getBestSellingProducts();
    }
}
