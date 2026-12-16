package com.example.Purchase_Service.service;

import com.example.Purchase_Service.entity.PurchaseOrder;
import com.example.Purchase_Service.repository.PurchaseOrderRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    // Create Purchase Order
    public PurchaseOrder createPurchaseOrder(PurchaseOrder purchaseOrder) {

        purchaseOrder.setStatus("CREATED");

        return purchaseOrderRepository.save(purchaseOrder);
    }

    // Get All Purchase Orders
    public List<PurchaseOrder> getAllPurchaseOrders() {

        return purchaseOrderRepository.findAll();
    }

    // Get Purchase Order By ID
    public PurchaseOrder getPurchaseOrderById(Long id) {

        return purchaseOrderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Purchase Order not found with ID: " + id));
    }


    public PurchaseOrder updatePurchaseOrderStatus(Long id, String status) {

        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Purchase Order not found with ID: " + id));

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        String newStatus = status.toUpperCase();

        if (!List.of("CREATED", "APPROVED", "RECEIVED", "CANCELLED")
                .contains(newStatus)) {
            throw new IllegalArgumentException("Invalid purchase order status");
        }

        purchaseOrder.setStatus(newStatus);

        return purchaseOrderRepository.save(purchaseOrder);
    }

}
