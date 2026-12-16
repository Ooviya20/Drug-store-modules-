
package com.ssn.healthcare.Order_Management_Service.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FefoAllocationResponse {

    private Long batchId;

    private String batchNumber;

    private Integer deductedQuantity;

    private Integer remainingQuantity;
}
