package com.ssn.healthcare.inventory.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DrugInventorySummaryResponse {

    private Long drugId;

    private Long totalBatches;

    private Long availableBatches;

    private Long totalAvailableQuantity;
}