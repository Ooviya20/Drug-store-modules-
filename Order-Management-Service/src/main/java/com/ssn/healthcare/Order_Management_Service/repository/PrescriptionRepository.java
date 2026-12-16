package com.ssn.healthcare.Order_Management_Service.repository;



import com.ssn.healthcare.Order_Management_Service.entity.Prescription;
import com.ssn.healthcare.Order_Management_Service.entity.PrescriptionStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository
        extends JpaRepository<Prescription, Long> {

    List<Prescription> findByStatus(PrescriptionStatus status);

    List<Prescription> findByCustomerPhone(String customerPhone);

    boolean existsByCustomerPhoneAndDoctorRegistrationNumberAndPrescriptionDate(
            String customerPhone,
            String doctorRegistrationNumber,
            java.time.LocalDate prescriptionDate
    );
}

