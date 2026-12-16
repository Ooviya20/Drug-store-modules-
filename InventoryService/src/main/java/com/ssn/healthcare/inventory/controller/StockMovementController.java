package com.ssn.healthcare.inventory.controller;

import com.ssn.healthcare.inventory.entity.StockMovement;
import com.ssn.healthcare.inventory.service.StockMovementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory/stock-movements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService stockMovementService;

    // Get all stock movements
    @GetMapping
    public List<StockMovement> getAllMovements() {
        return stockMovementService.getAllMovements();
    }

    // Get movements by batch ID
    @GetMapping("/batch/{batchId}")
    public List<StockMovement> getMovementsByBatchId(
            @PathVariable Long batchId) {

        return stockMovementService.getMovementsByBatchId(batchId);
    }

    // Get movements by drug ID
    @GetMapping("/drug/{drugId}")
    public List<StockMovement> getMovementsByDrugId(
            @PathVariable Long drugId) {

        return stockMovementService.getMovementsByDrugId(drugId);
    }
}