
package com.ssn.healthcare.inventory.controller;

import com.ssn.healthcare.inventory.dto.DrugInventorySummaryResponse;
import com.ssn.healthcare.inventory.dto.FefoStockOutResponse;
import com.ssn.healthcare.inventory.dto.InventorySummaryResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ssn.healthcare.inventory.entity.InventoryBatch;
import com.ssn.healthcare.inventory.service.InventoryBatchService;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/inventory/batches")
@RequiredArgsConstructor
public class InventoryBatchController {

    private final InventoryBatchService service;

    @PostMapping
    public ResponseEntity<InventoryBatch> addBatch(
            @RequestBody InventoryBatch batch) {

        InventoryBatch savedBatch = service.addBatch(batch);

        return new ResponseEntity<>(
                savedBatch, HttpStatus.CREATED);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<InventoryBatch>> addMultipleBatches(
            @RequestBody List<InventoryBatch> batches) {

        List<InventoryBatch> savedBatches =
                service.saveAllBatches(batches);

        return new ResponseEntity<>(savedBatches, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<InventoryBatch>> getAllBatches() {

        List<InventoryBatch> batches = service.getAllBatches();

        return new ResponseEntity<>(batches, HttpStatus.OK);
    }

    @PutMapping
    public ResponseEntity<InventoryBatch> updateBatch(
            @RequestParam Long batchId,
            @RequestBody InventoryBatch batch) {

        InventoryBatch updatedBatch = service.updateBatch(batchId, batch);

        return new ResponseEntity<>(updatedBatch, HttpStatus.OK);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteBatch(@RequestParam Long batchId) {

        service.deleteBatch(batchId);

        return ResponseEntity.noContent().build();

    }

    @GetMapping("/{batchId}")
    public ResponseEntity<InventoryBatch> getBatchById(
            @PathVariable Long batchId) {

        return ResponseEntity.ok(service.getBatchById(batchId));
    }

    @GetMapping("/expired")
    public ResponseEntity<List<InventoryBatch>> getExpiredBatches() {

        return ResponseEntity.ok(service.getExpiredBatches());
    }

    @PutMapping("/update-expired")
    public ResponseEntity<List<InventoryBatch>> updateExpiredBatches() {
        return ResponseEntity.ok(service.updateExpiredBatches());
    }

    @PutMapping("/update-stock-status")
    public ResponseEntity<List<InventoryBatch>> updateStockStatus() {

        return ResponseEntity.ok(service.updateStockStatus());
    }

    @PutMapping("/stock-in")
    public ResponseEntity<InventoryBatch> stockIn(
            @RequestParam Long batchId,
            @RequestParam Integer quantity) {

        return ResponseEntity.ok(
                service.stockIn(batchId, quantity)
        );
    }

    @PutMapping("/stock-out")
    public ResponseEntity<InventoryBatch> stockOut(
            @RequestParam Long batchId,
            @RequestParam Integer quantity) {

        return ResponseEntity.ok(
                service.stockOut(batchId, quantity)
        );
    }

    @PutMapping("/fefo-stock-out")
    public ResponseEntity<FefoStockOutResponse> fefoStockOut(
            @RequestParam Long drugId,
            @RequestParam Integer quantity) {

        return ResponseEntity.ok(
                service.fefoStockOut(drugId, quantity)
        );
    }
    @GetMapping("/summary")
    public ResponseEntity<InventorySummaryResponse> getInventorySummary() {

        return ResponseEntity.ok(
                service.getInventorySummary()
        );
    }

    @GetMapping("/drug-summary")
    public ResponseEntity<DrugInventorySummaryResponse> getDrugInventorySummary(
            @RequestParam Long drugId) {

        return ResponseEntity.ok(
                service.getDrugInventorySummary(drugId)
        );
    }

    @GetMapping("/near-expiry")
    public ResponseEntity<List<InventoryBatch>> getNearExpiryBatches() {

        return ResponseEntity.ok(
                service.getNearExpiryBatches()
        );
    }
}

