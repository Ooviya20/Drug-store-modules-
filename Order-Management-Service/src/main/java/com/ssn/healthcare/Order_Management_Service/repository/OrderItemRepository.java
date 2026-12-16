
package com.ssn.healthcare.Order_Management_Service.repository;

import com.ssn.healthcare.Order_Management_Service.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderOrderId(Long orderId);
}
