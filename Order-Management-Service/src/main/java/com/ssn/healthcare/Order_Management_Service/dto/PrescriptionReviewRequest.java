
package com.ssn.healthcare.Order_Management_Service.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionReviewRequest {

    private String doctorName;

    private String doctorRegistrationNumber;

    private LocalDate prescriptionDate;

    private List<PrescriptionReviewItemRequest> items;
}
