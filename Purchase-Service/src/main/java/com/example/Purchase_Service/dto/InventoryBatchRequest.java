package com.example.Purchase_Service.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryBatchRequest {

    private Long drugId;
    private String batchNumber;
    private String manufacturer;
    private Integer receivedQuantity;
    private Integer availableQuantity;
    private LocalDate receivedDate;
    private LocalDate expiryDate;
    private Integer reorderLevel;
    private String status;
}
