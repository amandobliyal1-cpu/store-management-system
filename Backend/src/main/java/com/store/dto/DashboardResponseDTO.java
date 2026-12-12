
package com.store.dto;

import java.math.BigDecimal;

public class DashboardResponseDTO {

    // Total sales information
    private Long totalSales;
    private BigDecimal totalRevenue;

    // Today's sales information
    private Long todaySales;
    private BigDecimal todayRevenue;

    // Inventory and customer information
    private Long totalProducts;
    private Long totalCustomers;
    private Long lowStockProducts;

    // Constructor
    public DashboardResponseDTO(
            Long totalSales,
            BigDecimal totalRevenue,
            Long todaySales,
            BigDecimal todayRevenue,
            Long totalProducts,
            Long totalCustomers,
            Long lowStockProducts) {

        this.totalSales = totalSales;
        this.totalRevenue = totalRevenue;

        this.todaySales = todaySales;
        this.todayRevenue = todayRevenue;

        this.totalProducts = totalProducts;
        this.totalCustomers = totalCustomers;
        this.lowStockProducts = lowStockProducts;
    }

    // Getters
    public Long getTotalSales() {
        return totalSales;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public Long getTodaySales() {
        return todaySales;
    }

    public BigDecimal getTodayRevenue() {
        return todayRevenue;
    }

    public Long getTotalProducts() {
        return totalProducts;
    }

    public Long getTotalCustomers() {
        return totalCustomers;
    }

    public Long getLowStockProducts() {
        return lowStockProducts;
    }
}
