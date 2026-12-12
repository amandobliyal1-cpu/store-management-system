
package com.store.service;

import com.store.dto.BestSellingProductDTO;
import com.store.dto.DashboardResponseDTO;
import com.store.repository.SaleRepository;
import com.store.repository.ProductRepository;
import com.store.repository.SaleItemRepository;
import com.store.repository.CustomerRepository;
import com.store.repository.InventoryRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DashboardService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final InventoryRepository inventoryRepository;
    private final SaleItemRepository saleItemRepository;

    public DashboardService(
            SaleRepository saleRepository,
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            InventoryRepository inventoryRepository,
            SaleItemRepository saleItemRepository) {

        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.inventoryRepository = inventoryRepository;
        this.saleItemRepository = saleItemRepository;
    }

    public List<BestSellingProductDTO> getBestSellingProducts() {
        return saleItemRepository.findBestSellingProducts();
    }

    public DashboardResponseDTO getDashboardSummary() {

        LocalDate today = LocalDate.now();

        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime tomorrowStart = today.plusDays(1).atStartOfDay();

        Long totalSales = saleRepository.countByStatusIsNullOrStatus(com.store.enums.SaleStatus.COMPLETED);

        BigDecimal totalRevenue =
                saleRepository.calculateTotalRevenue();

        Long todaySales = saleRepository.countSalesBetween(
                todayStart, tomorrowStart
        );

        BigDecimal todayRevenue =
                saleRepository.calculateRevenueBetween(
                        todayStart, tomorrowStart
                );

        Long totalProducts = productRepository.count();
        Long totalCustomers = customerRepository.count();

        Long lowStockProducts =
                inventoryRepository.countLowStockProducts();

        return new DashboardResponseDTO(
                totalSales,
                totalRevenue,
                todaySales,
                todayRevenue,
                totalProducts,
                totalCustomers,
                lowStockProducts
        );
    }
}
