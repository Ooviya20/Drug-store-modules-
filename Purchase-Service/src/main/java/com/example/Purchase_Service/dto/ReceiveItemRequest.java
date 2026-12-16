package com.example.Purchase_Service.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReceiveItemRequest {

    private Long drugId;
    private Integer receivedQuantity;
    private String batchNumber;
    private String manufacturer;
    private LocalDate expiryDate;
    private Integer reorderLevel;
}
