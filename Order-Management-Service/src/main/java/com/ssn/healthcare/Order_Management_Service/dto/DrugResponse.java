package com.ssn.healthcare.Order_Management_Service.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DrugResponse {

    private Long drugId;

    private String drugName;

    private BigDecimal sellingPrice;
}