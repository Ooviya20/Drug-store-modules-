package com.ssn.healthcare.Order_Management_Service.repository;


import com.ssn.healthcare.Order_Management_Service.entity.PrescriptionItem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionItemRepository
        extends JpaRepository<PrescriptionItem, Long> {

    List<PrescriptionItem> findByPrescriptionPrescriptionId(
            Long prescriptionId
    );
}

