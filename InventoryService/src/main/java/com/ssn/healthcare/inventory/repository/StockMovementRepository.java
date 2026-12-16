package com.ssn.healthcare.inventory.repository;

import com.ssn.healthcare.inventory.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository
        extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findByBatchIdOrderByMovementDateDesc(Long batchId);

    List<StockMovement> findByDrugIdOrderByMovementDateDesc(Long drugId);
}
