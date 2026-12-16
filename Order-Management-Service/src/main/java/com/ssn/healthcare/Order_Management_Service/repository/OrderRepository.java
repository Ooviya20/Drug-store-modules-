package com.ssn.healthcare.Order_Management_Service.repository;

import com.ssn.healthcare.Order_Management_Service.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerPhone(String customerPhone);

    List<Order> findByPrescriptionId(Long prescriptionId);
}
