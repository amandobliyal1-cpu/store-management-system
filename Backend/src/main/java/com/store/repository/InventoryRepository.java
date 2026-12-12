package com.store.repository;

import com.store.entity.Inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;

import java.util.Optional;


public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    // Existing methods
    Optional<Inventory> findByProductId(Long productId);

    /** Serializes stock-changing operations for a product. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.product.id = :productId")
    Optional<Inventory> findByProductIdForUpdate(@Param("productId") Long productId);

    boolean existsByProductId(Long productId);
    void deleteByProductId(Long productId);

    // NEW: Count products with low stock
    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.quantity <= i.reorderLevel")
    Long countLowStockProducts();
}