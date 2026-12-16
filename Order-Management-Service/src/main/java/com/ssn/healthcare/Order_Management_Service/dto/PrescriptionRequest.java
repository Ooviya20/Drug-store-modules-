package com.ssn.healthcare.Order_Management_Service.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionRequest {

    private String customerName;

    private String customerPhone;

    private String doctorName;

    private String doctorRegistrationNumber;

    private LocalDate prescriptionDate;

    private List<PrescriptionItemRequest> items;
}

