package com.example.Purchase_Service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "distributors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Distributor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long distributorId;

    @Column(nullable = false)
    private String distributorName;

    private String contactPerson;

    @Column(unique = true)
    private String email;

    private String phoneNumber;

    private String address;

    @Column(unique = true)
    private String licenseNumber;

    private String status;
}
