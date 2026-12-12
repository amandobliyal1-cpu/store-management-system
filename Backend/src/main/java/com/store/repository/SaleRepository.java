
package com.store.repository;

import com.store.entity.Sale;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Sale s WHERE s.id = :id")
    Optional<Sale> findByIdForUpdate(@Param("id") Long id);

    // Customer purchase history
    List<Sale> findByCustomerId(Long customerId);

    // Find sales created by a particular employee
    List<Sale> findByCreatedBy_Id(Long employeeId);

    boolean existsByCreatedBy_Id(Long employeeId);
    boolean existsByVoidedBy_Id(Long employeeId);

    long countByStatusIsNullOrStatus(com.store.enums.SaleStatus status);

    // Calculate total revenue
    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s WHERE (s.status IS NULL OR s.status = com.store.enums.SaleStatus.COMPLETED)")
    BigDecimal calculateTotalRevenue();

    // Count sales between two dates
    @Query("SELECT COUNT(s) FROM Sale s WHERE (s.status IS NULL OR s.status = com.store.enums.SaleStatus.COMPLETED) AND s.saleDate >= :start AND s.saleDate < :end")
    Long countSalesBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // Calculate revenue between two dates
    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s WHERE (s.status IS NULL OR s.status = com.store.enums.SaleStatus.COMPLETED) AND s.saleDate >= :start AND s.saleDate < :end")
    BigDecimal calculateRevenueBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
