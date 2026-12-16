package com.example.Purchase_Service.service;

import com.example.Purchase_Service.entity.Payment;
import com.example.Purchase_Service.entity.PurchaseOrder;
import com.example.Purchase_Service.repository.PaymentRepository;
import com.example.Purchase_Service.repository.PurchaseOrderRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    // Create Payment
    public Payment createPayment(Payment payment) {

        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findById(payment.getPurchaseOrderId())
                .orElseThrow(() ->
                        new RuntimeException("Purchase Order not found"));

        if (!"APPROVED".equals(purchaseOrder.getStatus())) {
            throw new IllegalArgumentException(
                    "Payment is allowed only for APPROVED purchase orders");
        }

        if (payment.getAmount() == null || payment.getAmount() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }

        if (payment.getPaymentMethod() == null ||
                !List.of("CASH", "UPI", "BANK_TRANSFER")
                        .contains(payment.getPaymentMethod().toUpperCase())) {
            throw new IllegalArgumentException("Invalid payment method");
        }

        payment.setDistributorId(purchaseOrder.getDistributorId());
        payment.setPaymentDate(LocalDate.now());
        payment.setPaymentStatus("COMPLETED");

        return paymentRepository.save(payment);
    }

    // Get All Payments
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Get Payments By Purchase Order
    public List<Payment> getPaymentsByPurchaseOrderId(Long purchaseOrderId) {
        return paymentRepository.findByPurchaseOrderId(purchaseOrderId);
    }
}

