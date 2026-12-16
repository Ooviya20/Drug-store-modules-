package com.ssn.healthcare.Order_Management_Service.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrderItemResponse {

    private Long drugId;

    private String drugName;

    private String dosageInstructions;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal subtotal;
}