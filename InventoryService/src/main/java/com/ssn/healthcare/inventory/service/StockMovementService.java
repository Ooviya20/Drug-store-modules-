package com.ssn.healthcare.inventory.service;

import com.ssn.healthcare.inventory.entity.StockMovement;
import com.ssn.healthcare.inventory.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository repository;

    public List<StockMovement> getAllMovements() {
        return repository.findAll();
    }

    public List<StockMovement> getMovementsByBatchId(Long batchId) {
        return repository.findByBatchIdOrderByMovementDateDesc(batchId);
    }

    public List<StockMovement> getMovementsByDrugId(Long drugId) {
        return repository.findByDrugIdOrderByMovementDateDesc(drugId);
    }
}