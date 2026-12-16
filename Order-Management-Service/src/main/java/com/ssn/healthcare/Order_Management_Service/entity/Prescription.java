package com.ssn.healthcare.Order_Management_Service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "prescriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long prescriptionId;

    private String customerName;

    private String customerPhone;

    private String doctorName;

    private String doctorRegistrationNumber;

    private String prescriptionFile;

    private LocalDate prescriptionDate;

    @Enumerated(EnumType.STRING)
    private PrescriptionStatus status = PrescriptionStatus.PENDING;

    private String verifiedBy;

    private LocalDateTime verifiedAt;

    private String rejectionReason;
}

