package com.ssn.healthcare.Order_Management_Service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrderRequest {

    @NotNull(message = "Prescription ID is required")
    @Positive(message = "Prescription ID must be positive")
    private Long prescriptionId;
}