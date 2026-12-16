package com.example.Purchase_Service.repository;

import com.example.Purchase_Service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByPurchaseOrderId(Long purchaseOrderId);

    List<Payment> findByDistributorId(Long distributorId);
}

