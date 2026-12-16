
package com.store.repository;

import com.store.entity.Category;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

  
    @Query(value = """
            SELECT *
            FROM categories
            WHERE id = :categoryId
            FOR UPDATE
            """, nativeQuery = true)
    Optional<Category> findByIdForSkuUpdate(
            @Param("categoryId") Long categoryId
    );
}
