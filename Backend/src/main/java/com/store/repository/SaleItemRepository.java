
package com.store.repository;

import com.store.dto.BestSellingProductDTO;
import com.store.entity.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SaleItemRepository
        extends JpaRepository<SaleItem, Long> {

    // Find sale items by sale ID
    List<SaleItem> findBySaleId(Long saleId);
    boolean existsByProductId(Long productId);


    // Get best-selling products
    @Query("""
        SELECT new com.store.dto.BestSellingProductDTO(
            p.id,
            p.name,
            SUM(si.quantity),
            SUM(si.subtotal)
        )
        FROM SaleItem si
        JOIN si.product p
        WHERE (si.sale.status IS NULL OR si.sale.status = com.store.enums.SaleStatus.COMPLETED)
        GROUP BY p.id, p.name
        ORDER BY SUM(si.quantity) DESC
    """)
    List<BestSellingProductDTO> findBestSellingProducts();
}
