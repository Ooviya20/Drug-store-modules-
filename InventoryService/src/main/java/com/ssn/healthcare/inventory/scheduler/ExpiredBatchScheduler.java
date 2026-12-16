package com.ssn.healthcare.inventory.scheduler;

import com.ssn.healthcare.inventory.service.InventoryBatchService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExpiredBatchScheduler {

    private final InventoryBatchService inventoryBatchService;

    @Scheduled(cron = "0 * * * * *", zone = "Asia/Kolkata")
    public void checkExpiredBatches() {

        System.out.println("Checking expired medicine batches...");

        inventoryBatchService.updateExpiredBatches();

        System.out.println("Expired batch status updated successfully.");
    }

    @Scheduled(fixedRate = 1800000)
    public void checkLowStock() {

        System.out.println("Checking low stock batches...");

        inventoryBatchService.updateStockStatus();

        System.out.println("Stock status updated successfully.");
    }

}