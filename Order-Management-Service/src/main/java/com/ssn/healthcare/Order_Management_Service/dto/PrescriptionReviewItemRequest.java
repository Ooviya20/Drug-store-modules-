
package com.ssn.healthcare.Order_Management_Service.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionReviewItemRequest {

    private Long drugId;

    private String dosageInstructions;

    private Integer prescribedQuantity;
}
