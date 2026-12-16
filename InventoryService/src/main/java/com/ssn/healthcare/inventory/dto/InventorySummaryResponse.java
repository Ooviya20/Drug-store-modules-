package com.ssn.healthcare.inventory.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventorySummaryResponse {

    private Long totalBatches;
    private Long availableBatches;
    private Long lowStockBatches;
    private Long outOfStockBatches;
    private Long expiredBatches;
}