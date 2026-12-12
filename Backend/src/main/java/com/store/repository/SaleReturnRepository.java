
package com.store.repository;

import com.store.entity.SaleReturn;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface SaleReturnRepository extends JpaRepository<SaleReturn, Long> {

	List<SaleReturn> findByRequestedById(Long userId);

	boolean existsByRequestedBy_Id(Long userId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT sr FROM SaleReturn sr WHERE sr.id = :id")
	Optional<SaleReturn> findByIdForUpdate(@Param("id") Long id);
}
