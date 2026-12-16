package com.example.Purchase_Service.service;



import com.example.Purchase_Service.client.InventoryClient;
import com.example.Purchase_Service.dto.InventoryBatchRequest;
import com.example.Purchase_Service.dto.ReceiveItemRequest;
import com.example.Purchase_Service.dto.ReceivePurchaseOrderRequest;
import com.example.Purchase_Service.entity.PurchaseOrder;
import com.example.Purchase_Service.entity.PurchaseOrderItem;
import com.example.Purchase_Service.repository.PurchaseOrderItemRepository;
import com.example.Purchase_Service.repository.PurchaseOrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PurchaseOrderItemService {

    private final PurchaseOrderItemRepository itemRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final InventoryClient inventoryClient;
    // Add item to purchase order
    public PurchaseOrderItem addPurchaseOrderItem(
            PurchaseOrderItem item) {

        purchaseOrderRepository.findById(item.getPurchaseOrderId())
                .orElseThrow(() ->
                        new RuntimeException("Purchase Order not found"));

        if (item.getQuantity() == null || item.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        if (item.getUnitPrice() == null || item.getUnitPrice() <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero");
        }

        item.setSubtotal(item.getQuantity() * item.getUnitPrice());

        PurchaseOrderItem savedItem = itemRepository.save(item);

// Calculate total amount from all purchase order items
        double totalAmount = itemRepository
                .findByPurchaseOrderId(item.getPurchaseOrderId())
                .stream()
                .mapToDouble(PurchaseOrderItem::getSubtotal)
                .sum();

// Update purchase order total
        var purchaseOrder = purchaseOrderRepository
                .findById(item.getPurchaseOrderId())
                .orElseThrow(() ->
                        new RuntimeException("Purchase Order not found"));

        purchaseOrder.setTotalAmount(totalAmount);

        purchaseOrderRepository.save(purchaseOrder);

        return savedItem;
    }

    // Get all items for a purchase order
    public List<PurchaseOrderItem> getItemsByPurchaseOrderId(Long purchaseOrderId) {

        purchaseOrderRepository.findById(purchaseOrderId)
                .orElseThrow(() ->
                        new RuntimeException("Purchase Order not found"));

        return itemRepository.findByPurchaseOrderId(purchaseOrderId);
    }

    public Double recalculateTotal(Long purchaseOrderId) {

        var purchaseOrder = purchaseOrderRepository
                .findById(purchaseOrderId)
                .orElseThrow(() ->
                        new RuntimeException("Purchase Order not found"));

        double totalAmount = itemRepository
                .findByPurchaseOrderId(purchaseOrderId)
                .stream()
                .mapToDouble(PurchaseOrderItem::getSubtotal)
                .sum();

        purchaseOrder.setTotalAmount(totalAmount);

        purchaseOrderRepository.save(purchaseOrder);

        return totalAmount;
    }

    @Transactional
    public String receivePurchaseOrder(
            Long purchaseOrderId,
            ReceivePurchaseOrderRequest request,
            String authorization) {

        // 1. Check purchase order
        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findById(purchaseOrderId)
                .orElseThrow(() ->
                        new RuntimeException("Purchase Order not found"));

        // 2. Check order status
        if ("RECEIVED".equals(purchaseOrder.getStatus())) {
            throw new IllegalStateException(
                    "This Purchase Order has already been received");
        }

        if (!"APPROVED".equals(purchaseOrder.getStatus())) {
            throw new IllegalArgumentException(
                    "Only APPROVED purchase orders can be received");
        }

        // 3. Get ordered items
        List<PurchaseOrderItem> orderedItems =
                itemRepository.findByPurchaseOrderId(purchaseOrderId);

        if (orderedItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "No items found in this purchase order");
        }

        if (request.getItems() == null ||
                request.getItems().size() != orderedItems.size()) {
            throw new IllegalArgumentException(
                    "Received items must match all ordered items");
        }

        // 4. Create a map of ordered items
        Map<Long, PurchaseOrderItem> orderedMap = new HashMap<>();

        for (PurchaseOrderItem item : orderedItems) {
            if (orderedMap.put(item.getDrugId(), item) != null) {
                throw new IllegalArgumentException(
                        "Duplicate drug IDs in purchase order are not supported yet");
            }
        }

        // 5. Validate and send batches to Inventory Service
        Set<Long> receivedDrugIds = new HashSet<>();

        for (ReceiveItemRequest received : request.getItems()) {

            PurchaseOrderItem ordered =
                    orderedMap.get(received.getDrugId());

            if (ordered == null ||
                    !receivedDrugIds.add(received.getDrugId())) {
                throw new IllegalArgumentException(
                        "Invalid or duplicate received drug ID: "
                                + received.getDrugId());
            }

            if (received.getReceivedQuantity() == null ||
                    !received.getReceivedQuantity().equals(
                            ordered.getQuantity())) {
                throw new IllegalArgumentException(
                        "Received quantity must match ordered quantity for drug ID: "
                                + received.getDrugId());
            }

            if (received.getBatchNumber() == null ||
                    received.getBatchNumber().isBlank()) {
                throw new IllegalArgumentException(
                        "Batch number is required");
            }

            if (received.getExpiryDate() == null ||
                    !received.getExpiryDate().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Expiry date must be in the future");
            }

            if (received.getManufacturer() == null ||
                    received.getManufacturer().isBlank()) {
                throw new IllegalArgumentException(
                        "Manufacturer is required");
            }

            if (received.getReorderLevel() == null ||
                    received.getReorderLevel() < 0) {
                throw new IllegalArgumentException(
                        "Reorder level cannot be negative");
            }

            InventoryBatchRequest batch = new InventoryBatchRequest();

            batch.setDrugId(received.getDrugId());
            batch.setBatchNumber(received.getBatchNumber());
            batch.setManufacturer(received.getManufacturer());
            batch.setReceivedQuantity(received.getReceivedQuantity());
            batch.setAvailableQuantity(received.getReceivedQuantity());
            batch.setReceivedDate(LocalDate.now());
            batch.setExpiryDate(received.getExpiryDate());
            batch.setReorderLevel(received.getReorderLevel());
            batch.setStatus("AVAILABLE");

            inventoryClient.addBatch(authorization, batch);
        }

        // 6. Update purchase order status
        purchaseOrder.setStatus("RECEIVED");
        purchaseOrderRepository.save(purchaseOrder);

        return "Purchase Order received successfully and inventory updated";
    }


}

