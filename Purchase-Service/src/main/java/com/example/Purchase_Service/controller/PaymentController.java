package com.example.Purchase_Service.controller;

import com.example.Purchase_Service.entity.Payment;
import com.example.Purchase_Service.service.PaymentService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // Create Payment
    @PostMapping
    public ResponseEntity<Payment> createPayment(
            @RequestBody Payment payment) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.createPayment(payment));
    }

    // Get All Payments
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {

        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    // Get Payments By Purchase Order ID
    @GetMapping("/purchase-order/{purchaseOrderId}")
    public ResponseEntity<List<Payment>> getPaymentsByPurchaseOrderId(
            @PathVariable Long purchaseOrderId) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByPurchaseOrderId(purchaseOrderId));
    }
}

