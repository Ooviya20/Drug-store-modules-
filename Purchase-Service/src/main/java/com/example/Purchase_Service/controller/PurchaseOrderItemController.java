package com.example.Purchase_Service.controller;
import com.example.Purchase_Service.dto.ReceivePurchaseOrderRequest;
import com.example.Purchase_Service.entity.PurchaseOrderItem;
import com.example.Purchase_Service.service.PurchaseOrderItemService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderItemController {

    private final PurchaseOrderItemService itemService;

    // Add medicine to purchase order
    @PostMapping("/{purchaseOrderId}/items")
    public ResponseEntity<PurchaseOrderItem> addItem(
            @PathVariable Long purchaseOrderId,
            @RequestBody PurchaseOrderItem item) {

        item.setPurchaseOrderId(purchaseOrderId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(itemService.addPurchaseOrderItem(item));
    }

    // Get all items in a purchase order
    @GetMapping("/{purchaseOrderId}/items")
    public ResponseEntity<List<PurchaseOrderItem>> getItems(
            @PathVariable Long purchaseOrderId) {

        return ResponseEntity.ok(
                itemService.getItemsByPurchaseOrderId(purchaseOrderId));
    }

    // Recalculate Purchase Order Total
    @PutMapping("/{purchaseOrderId}/recalculate-total")
    public ResponseEntity<Double> recalculateTotal(
            @PathVariable Long purchaseOrderId) {

        return ResponseEntity.ok(
                itemService.recalculateTotal(purchaseOrderId));
    }

    // Receive Purchase Order
    @PostMapping("/{purchaseOrderId}/receive")
    public ResponseEntity<String> receivePurchaseOrder(
            @PathVariable Long purchaseOrderId,
            @RequestBody ReceivePurchaseOrderRequest request,
            @RequestHeader("Authorization") String authorization) {

        return ResponseEntity.ok(
                itemService.receivePurchaseOrder(
                        purchaseOrderId,
                        request,
                        authorization
                ));
    }
}