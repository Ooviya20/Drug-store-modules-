
package com.ssn.healthcare.Order_Management_Service.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class FefoStockOutResponse {

    private Long drugId;

    private Integer requestedQuantity;

    private Integer totalDeductedQuantity;

    private List<FefoAllocationResponse> allocations;
}
