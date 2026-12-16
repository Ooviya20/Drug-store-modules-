
package com.ssn.healthcare.inventory.service;

import com.ssn.healthcare.inventory.dto.DrugInventorySummaryResponse;
import com.ssn.healthcare.inventory.dto.FefoAllocationResponse;
import com.ssn.healthcare.inventory.dto.FefoStockOutResponse;
import com.ssn.healthcare.inventory.dto.InventorySummaryResponse;
import com.ssn.healthcare.inventory.entity.StockMovement;
import com.ssn.healthcare.inventory.exception.BatchNotFoundException;
import com.ssn.healthcare.inventory.repository.StockMovementRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Service;


import com.ssn.healthcare.inventory.entity.InventoryBatch;
import com.ssn.healthcare.inventory.repository.InventoryBatchRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Service
@AllArgsConstructor
public class InventoryBatchService {

    private final InventoryBatchRepository repository;

    private final StockMovementRepository stockMovementRepository;

    public InventoryBatch addBatch(InventoryBatch batch) {
        validateBatch(batch);
        return repository.save(batch);
    }

    @Transactional
    public List<InventoryBatch> saveAllBatches(List<InventoryBatch> batches) {

        if (batches == null || batches.isEmpty()) {
            throw new IllegalArgumentException("Batch list cannot be empty");
        }

        Set<String> batchKeys = new HashSet<>();

        for (InventoryBatch batch : batches) {

            // 1. Validate individual batch
            validateBatch(batch);

            // 2. Create unique key
            String key = batch.getDrugId() + ":" +
                    batch.getBatchNumber().trim().toUpperCase();

            // 3. Check duplicate inside request
            if (!batchKeys.add(key)) {
                throw new IllegalArgumentException(
                        "Duplicate batch in request: " + batch.getBatchNumber());
            }

            // 4. Check duplicate in database
            boolean exists = repository.existsByDrugIdAndBatchNumber(
                    batch.getDrugId(),
                    batch.getBatchNumber().trim()
            );

            if (exists) {
                throw new IllegalArgumentException(
                        "Batch already exists: " + batch.getBatchNumber());
            }
        }

        // 5. Save only after validation
        return repository.saveAll(batches);
    }

    public List<InventoryBatch> getAllBatches() {
        return repository.findAll();
    }

    public InventoryBatch updateBatch(Long batchId, InventoryBatch updatedBatch) {

        InventoryBatch existingBatch = repository.findById(batchId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Batch not found with ID: " + batchId));

        validateBatch(updatedBatch);

        boolean duplicateExists =
                repository.existsByDrugIdAndBatchNumberAndBatchIdNot(
                        updatedBatch.getDrugId(),
                        updatedBatch.getBatchNumber().trim(),
                        batchId
                );

        if (duplicateExists) {
            throw new IllegalArgumentException(
                    "Batch already exists: " + updatedBatch.getBatchNumber()
            );
        }

        existingBatch.setDrugId(updatedBatch.getDrugId());
        existingBatch.setBatchNumber(updatedBatch.getBatchNumber().trim());
        existingBatch.setManufacturer(updatedBatch.getManufacturer());
        existingBatch.setReceivedQuantity(updatedBatch.getReceivedQuantity());
        existingBatch.setAvailableQuantity(updatedBatch.getAvailableQuantity());
        existingBatch.setReceivedDate(updatedBatch.getReceivedDate());
        existingBatch.setExpiryDate(updatedBatch.getExpiryDate());
        existingBatch.setReorderLevel(updatedBatch.getReorderLevel());
        existingBatch.setStatus(updatedBatch.getStatus());

        return repository.save(existingBatch);
    }

    public void deleteBatch(Long batchId) {

        InventoryBatch batch = repository.findById(batchId)
                .orElseThrow(() ->
                        new BatchNotFoundException("Batch not found with ID: " + batchId)
                );

        repository.delete(batch);
        System.out.println("Deleted Successfully");
    }

    private void validateBatch(InventoryBatch batch) {

        if (batch.getDrugId() == null) {
            throw new IllegalArgumentException("Drug ID is required");
        }

        if (batch.getBatchNumber() == null ||
                batch.getBatchNumber().isBlank()) {
            throw new IllegalArgumentException("Batch number is required");
        }

        if (batch.getReceivedQuantity() == null ||
                batch.getReceivedQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Received quantity must be greater than zero");
        }

        if (batch.getAvailableQuantity() == null ||
                batch.getAvailableQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Available quantity cannot be negative");
        }

        if (batch.getAvailableQuantity() > batch.getReceivedQuantity()) {
            throw new IllegalArgumentException(
                    "Available quantity cannot exceed received quantity");
        }

        if (batch.getReceivedDate() == null ||
                batch.getExpiryDate() == null) {
            throw new IllegalArgumentException(
                    "Received date and expiry date are required");
        }

        if (!batch.getExpiryDate().isAfter(batch.getReceivedDate())) {
            throw new IllegalArgumentException(
                    "Expiry date must be after received date");
        }

        if (!batch.getExpiryDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Expired medicines cannot be added to inventory"
            );
        }

        if (batch.getReorderLevel() == null || batch.getReorderLevel() < 0) {
            throw new IllegalArgumentException(
                    "Reorder level cannot be null or negative");
        }

        if ("OUT_OF_STOCK".equals(batch.getStatus())
                && batch.getAvailableQuantity() != 0) {

            throw new IllegalArgumentException(
                    "Out of stock batch must have zero available quantity");
        }

        if (("AVAILABLE".equals(batch.getStatus())
                || "LOW_STOCK".equals(batch.getStatus()))
                && batch.getAvailableQuantity() == 0) {

            throw new IllegalArgumentException(
                    "Available and low stock batches must have positive quantity");
        }


    }
//    public InventoryBatch saveBatch(InventoryBatch batch) {
//
//        validateBatch(batch);
//
//        return repository.save(batch);
//    }

    public InventoryBatch getBatchById(Long batchId) {
        return repository.findById(batchId)
                .orElseThrow(() -> new BatchNotFoundException(
                        "Batch not found with ID: " + batchId));
    }

    public List<InventoryBatch> getExpiredBatches() {

        return repository.findByExpiryDateBefore(LocalDate.now());
    }

    @Transactional
    public List<InventoryBatch> updateExpiredBatches() {

        List<InventoryBatch> expiredBatches =
                repository.findByExpiryDateBefore(LocalDate.now());

        for (InventoryBatch batch : expiredBatches) {
            batch.setStatus("EXPIRED");
        }

        return repository.saveAll(expiredBatches);
    }
     //LOW STOCK MANAGEMENT AUTOMATIC UPDATE
    @Transactional
    public List<InventoryBatch> updateStockStatus() {

        List<InventoryBatch> batches = repository.findAll();

        for (InventoryBatch batch : batches) {

            if (batch.getExpiryDate().isBefore(LocalDate.now())) {
                batch.setStatus("EXPIRED");
                continue;
            }

            if (batch.getAvailableQuantity() == 0) {
                batch.setStatus("OUT_OF_STOCK");
            }
            else if (batch.getAvailableQuantity() <= batch.getReorderLevel()) {
                batch.setStatus("LOW_STOCK");
            }
            else {
                batch.setStatus("AVAILABLE");
            }
        }

        return repository.saveAll(batches);
    }

    // STOCK-IN & STOCK-OUT
    @Transactional
    public InventoryBatch stockIn(Long batchId, Integer quantity) {

        InventoryBatch batch = repository.findById(batchId)
                .orElseThrow(() ->
                        new BatchNotFoundException(
                                "Batch not found with ID: " + batchId));

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Stock-in quantity must be greater than zero");
        }

        // Store the previous stock quantity
        Integer previousQuantity = batch.getAvailableQuantity();

        // Calculate updated quantity
        int updatedQuantity = previousQuantity + quantity;

        batch.setAvailableQuantity(updatedQuantity);

        if (updatedQuantity == 0) {
            batch.setStatus("OUT_OF_STOCK");
        } else if (updatedQuantity <= batch.getReorderLevel()) {
            batch.setStatus("LOW_STOCK");
        } else {
            batch.setStatus("AVAILABLE");
        }

        // Save updated batch
        InventoryBatch savedBatch = repository.save(batch);

        // Save stock movement history
        saveStockMovement(
                savedBatch,
                "STOCK_IN",
                quantity,
                previousQuantity,
                updatedQuantity,
                "Stock received"
        );

        return savedBatch;
    }

    @Transactional
    public InventoryBatch stockOut(Long batchId, Integer quantity) {

        InventoryBatch batch = repository.findById(batchId)
                .orElseThrow(() ->
                        new BatchNotFoundException(
                                "Batch not found with ID: " + batchId));

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Stock-out quantity must be greater than zero");
        }

        if (batch.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Cannot issue expired medicines");
        }

        if (batch.getAvailableQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock available");
        }

        // Store previous stock quantity
        Integer previousQuantity = batch.getAvailableQuantity();

        // Calculate updated quantity
        int updatedQuantity = previousQuantity - quantity;

        batch.setAvailableQuantity(updatedQuantity);

        if (updatedQuantity == 0) {
            batch.setStatus("OUT_OF_STOCK");
        } else if (updatedQuantity <= batch.getReorderLevel()) {
            batch.setStatus("LOW_STOCK");
        } else {
            batch.setStatus("AVAILABLE");
        }

        // Save updated batch
        InventoryBatch savedBatch = repository.save(batch);

        // Save stock movement history
        saveStockMovement(
                savedBatch,
                "STOCK_OUT",
                quantity,
                previousQuantity,
                updatedQuantity,
                "Medicine issued"
        );

        return savedBatch;
    }
    //FIRST EXPIRY FIRST OUT
    @Transactional
    public FefoStockOutResponse fefoStockOut(Long drugId, Integer requestedQuantity) {

        if (requestedQuantity == null || requestedQuantity <= 0) {
            throw new IllegalArgumentException(
                    "Requested quantity must be greater than zero");
        }

        List<InventoryBatch> batches =
                repository.findByDrugIdAndStatusInAndAvailableQuantityGreaterThanAndExpiryDateAfterOrderByExpiryDateAsc(
                        drugId,
                        List.of("AVAILABLE", "LOW_STOCK"),
                        0,
                        LocalDate.now()
                );

        int totalAvailable = batches.stream()
                .mapToInt(InventoryBatch::getAvailableQuantity)
                .sum();

        if (totalAvailable < requestedQuantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock for drug ID: " + drugId);
        }

        int remainingQuantity = requestedQuantity;

        List<FefoAllocationResponse> allocations = new ArrayList<>();

        int totalDeductedQuantity = 0;

        for (InventoryBatch batch : batches) {

            if (remainingQuantity == 0) {
                break;
            }

            // Store previous quantity
            Integer previousQuantity = batch.getAvailableQuantity();

            int deductQuantity = Math.min(
                    remainingQuantity,
                    previousQuantity
            );

            int updatedQuantity = previousQuantity - deductQuantity;

            batch.setAvailableQuantity(updatedQuantity);

            FefoAllocationResponse allocation = new FefoAllocationResponse();

            allocation.setBatchId(batch.getBatchId());
            allocation.setBatchNumber(batch.getBatchNumber());
            allocation.setDeductedQuantity(deductQuantity);
            allocation.setRemainingQuantity(updatedQuantity);

            allocations.add(allocation);

            totalDeductedQuantity += deductQuantity;

            if (updatedQuantity == 0) {
                batch.setStatus("OUT_OF_STOCK");
            } else if (updatedQuantity <= batch.getReorderLevel()) {
                batch.setStatus("LOW_STOCK");
            } else {
                batch.setStatus("AVAILABLE");
            }

            // Record movement history for this batch
            saveStockMovement(
                    batch,
                    "STOCK_OUT",
                    deductQuantity,
                    previousQuantity,
                    updatedQuantity,
                    "FEFO stock-out"
            );

            remainingQuantity -= deductQuantity;
        }

        repository.saveAll(batches);

        FefoStockOutResponse response = new FefoStockOutResponse();

        response.setDrugId(drugId);
        response.setRequestedQuantity(requestedQuantity);
        response.setTotalDeductedQuantity(totalDeductedQuantity);
        response.setAllocations(allocations);

        return response;
    }
   //TOTAL BATCHES,AVAILABE,OUT_OF_STOCK,EXPIRED
    public InventorySummaryResponse getInventorySummary() {

        InventorySummaryResponse response = new InventorySummaryResponse();

        response.setTotalBatches(repository.count());

        response.setAvailableBatches(
                repository.countByStatus("AVAILABLE"));

        response.setLowStockBatches(
                repository.countByStatus("LOW_STOCK"));

        response.setOutOfStockBatches(
                repository.countByStatus("OUT_OF_STOCK"));

        response.setExpiredBatches(
                repository.countByStatus("EXPIRED"));

        return response;
    }
   //DrugInventorySummaryResponse
    public DrugInventorySummaryResponse getDrugInventorySummary(Long drugId) {

        List<InventoryBatch> batches = repository.findByDrugId(drugId);

        DrugInventorySummaryResponse response =
                new DrugInventorySummaryResponse();

        response.setDrugId(drugId);

        response.setTotalBatches((long) batches.size());

        List<InventoryBatch> usableBatches = batches.stream()
                .filter(batch ->
                        ("AVAILABLE".equals(batch.getStatus())
                                || "LOW_STOCK".equals(batch.getStatus()))
                                && batch.getExpiryDate().isAfter(LocalDate.now())
                                && batch.getAvailableQuantity() > 0
                )
                .toList();

        response.setAvailableBatches((long) usableBatches.size());

        response.setTotalAvailableQuantity(
                usableBatches.stream()
                        .mapToLong(InventoryBatch::getAvailableQuantity)
                        .sum()
        );

        return response;
    }
   //NearExpiryBatches
    public List<InventoryBatch> getNearExpiryBatches() {

        LocalDate today = LocalDate.now();

        LocalDate next30Days = today.plusDays(30);

        return repository
                .findByExpiryDateBetweenAndStatusInAndAvailableQuantityGreaterThanOrderByExpiryDateAsc(
                        today,
                        next30Days,
                        List.of("AVAILABLE", "LOW_STOCK"),
                        0
                );
    }
    //STOCKMOVEMENT TRACKING
    private void saveStockMovement(
            InventoryBatch batch,
            String movementType,
            Integer quantity,
            Integer previousQuantity,
            Integer updatedQuantity,
            String remarks) {

        StockMovement movement = new StockMovement();

        movement.setBatchId(batch.getBatchId());
        movement.setDrugId(batch.getDrugId());
        movement.setBatchNumber(batch.getBatchNumber());

        movement.setMovementType(movementType);
        movement.setQuantity(quantity);

        movement.setPreviousQuantity(previousQuantity);
        movement.setUpdatedQuantity(updatedQuantity);

        movement.setMovementDate(LocalDateTime.now());
        movement.setRemarks(remarks);

        stockMovementRepository.save(movement);
    }
}

