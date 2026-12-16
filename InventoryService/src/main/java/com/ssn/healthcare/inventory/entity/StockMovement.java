package com.ssn.healthcare.inventory.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long movementId;

    private Long batchId;

    private Long drugId;

    private String batchNumber;

    private String movementType;

    private Integer quantity;

    private Integer previousQuantity;

    private Integer updatedQuantity;

    private LocalDateTime movementDate;

    private String remarks;
}