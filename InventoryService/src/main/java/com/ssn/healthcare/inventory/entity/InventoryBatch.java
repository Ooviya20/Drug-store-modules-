package com.ssn.healthcare.inventory.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "inventory_batches",uniqueConstraints = {
        @UniqueConstraint(
                columnNames = {"drug_id", "batch_number"}
        )
})
public class InventoryBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long batchId;

    @Column(name = "drug_id", nullable = false)
    private Long drugId;

    @Column(name = "batch_number", nullable = false)
    private String batchNumber;

    private String manufacturer;

    private Integer receivedQuantity;

    private Integer availableQuantity;

    private LocalDate receivedDate;

    private LocalDate expiryDate;

    private Integer reorderLevel;

    private String status;
}
