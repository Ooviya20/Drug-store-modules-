package com.ssn.healthcare.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssn.healthcare.inventory.entity.InventoryBatch;

import java.time.LocalDate;
import java.util.List;

public interface InventoryBatchRepository
        extends JpaRepository<InventoryBatch, Long> {
    boolean existsByDrugIdAndBatchNumber(Long drugId, String batchNumber);
    boolean existsByDrugIdAndBatchNumberAndBatchIdNot(
            Long drugId,
            String batchNumber,
            Long batchId
    );

    List<InventoryBatch> findByExpiryDateBefore(LocalDate today);

    List<InventoryBatch> findByDrugIdAndStatusInAndAvailableQuantityGreaterThanAndExpiryDateAfterOrderByExpiryDateAsc(
            Long drugId,
            List<String> statuses,
            Integer quantity,
            LocalDate today
    );

    Long countByStatus(String status);
    List<InventoryBatch> findByDrugId(Long drugId);
    List<InventoryBatch>
    findByExpiryDateBetweenAndStatusInAndAvailableQuantityGreaterThanOrderByExpiryDateAsc(
            LocalDate startDate,
            LocalDate endDate,
            List<String> statuses,
            Integer quantity
    );

}