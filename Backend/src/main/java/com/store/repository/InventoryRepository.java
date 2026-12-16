
package com.store.repository;

import com.store.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    // Find inventory by product ID
    Optional<Inventory> findByProductId(Long productId);

    @Query(value = """
            SELECT *
            FROM inventory
            WHERE product_id = :productId
            FOR UPDATE
            """, nativeQuery = true)
    Optional<Inventory> findByProductIdForUpdate(
            @Param("productId") Long productId
    );

    // Check whether inventory exists for a product
    boolean existsByProductId(Long productId);

    // Delete inventory by product ID
    void deleteByProductId(Long productId);

    // Count products with low stock
    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.quantity <= i.reorderLevel")
    Long countLowStockProducts();
}
