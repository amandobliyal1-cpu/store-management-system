
package com.store.repository;

import com.store.entity.SaleReturnItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SaleReturnItemRepository
        extends JpaRepository<SaleReturnItem, Long> {

    List<SaleReturnItem> findBySaleReturnId(Long saleReturnId);

    @Query("SELECT COALESCE(SUM(sri.quantity), 0) FROM SaleReturnItem sri " +
           "WHERE sri.saleItem.id = :saleItemId")
    Long sumNonRejectedReturnedQuantity(@Param("saleItemId") Long saleItemId);
}
