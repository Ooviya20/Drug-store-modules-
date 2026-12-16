
package com.example.Drug_Information_Service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "drugs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Drug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long drugId;

    @NotBlank(message = "Drug name is required")
    private String drugName;

    @NotBlank(message = "Composition is required")
    private String composition;

    @NotBlank(message = "Dosage is required")
    private String dosage;

    @NotBlank(message = "Manufacturer is required")
    private String manufacturer;

    private String description;

    @DecimalMin(value = "0.01", message = "Selling price must be greater than zero")
    private BigDecimal sellingPrice;
}
