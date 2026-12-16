
package com.ssn.healthcare.Order_Management_Service.service;

import com.ssn.healthcare.Order_Management_Service.client.DrugClient;
import com.ssn.healthcare.Order_Management_Service.client.InventoryClient;
import com.ssn.healthcare.Order_Management_Service.dto.*;
import com.ssn.healthcare.Order_Management_Service.entity.*;
import com.ssn.healthcare.Order_Management_Service.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final DrugClient drugClient;
    private final InventoryClient inventoryClient;

    // CREATE ORDER FROM APPROVED PRESCRIPTION
    @Transactional
    public OrderResponse createOrder(Long prescriptionId) {

        // 1. Find prescription
        Prescription prescription = prescriptionRepository
                .findById(prescriptionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Prescription not found"
                ));

        // 2. Check prescription approval
        if (prescription.getStatus() != PrescriptionStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only approved prescriptions can create orders"
            );
        }

        // 3. Prevent duplicate orders
        if (!orderRepository.findByPrescriptionId(prescriptionId).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An order already exists for this prescription"
            );
        }

        // 4. Retrieve prescription medicines
        List<PrescriptionItem> prescriptionItems =
                prescriptionItemRepository
                        .findByPrescriptionPrescriptionId(prescriptionId);

        if (prescriptionItems.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No medicines found in this prescription"
            );
        }

        // 5. Create order
        Order order = new Order();

        order.setPrescriptionId(prescriptionId);
        order.setCustomerName(prescription.getCustomerName());
        order.setCustomerPhone(prescription.getCustomerPhone());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.CREATED);
        order.setTotalAmount(BigDecimal.ZERO);

        order = orderRepository.save(order);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> savedItems = new ArrayList<>();

        // 6. Fetch drug details, deduct stock and calculate prices
        for (PrescriptionItem prescriptionItem : prescriptionItems) {

            // Fetch drug details
            DrugResponse drug = drugClient.getDrugById(
                    prescriptionItem.getDrugId()
            );

            if (drug == null ||
                    drug.getSellingPrice() == null ||
                    drug.getSellingPrice().compareTo(BigDecimal.ZERO) <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Valid selling price not found for drug ID: "
                                + prescriptionItem.getDrugId()
                );
            }

            // Deduct stock using FEFO
            FefoStockOutResponse stockResponse =
                    inventoryClient.fefoStockOut(
                            prescriptionItem.getDrugId(),
                            prescriptionItem.getPrescribedQuantity()
                    );

            // Verify stock deduction
            if (stockResponse == null ||
                    stockResponse.getTotalDeductedQuantity() == null ||
                    !stockResponse.getTotalDeductedQuantity()
                            .equals(prescriptionItem.getPrescribedQuantity())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for drug ID: "
                                + prescriptionItem.getDrugId()
                );
            }

            // Calculate price
            BigDecimal unitPrice = drug.getSellingPrice();

            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(
                            prescriptionItem.getPrescribedQuantity()
                    )
            );

            // Create order item
            OrderItem item = new OrderItem();

            item.setDrugId(prescriptionItem.getDrugId());
            item.setDrugName(drug.getDrugName());

            item.setDosageInstructions(
                    prescriptionItem.getDosageInstructions()
            );

            item.setQuantity(
                    prescriptionItem.getPrescribedQuantity()
            );

            item.setUnitPrice(unitPrice);
            item.setSubtotal(subtotal);
            item.setOrder(order);

            savedItems.add(item);

            totalAmount = totalAmount.add(subtotal);
        }

        // 7. Save order items
        orderItemRepository.saveAll(savedItems);

        // 8. Update order total
        order.setTotalAmount(totalAmount);
        order = orderRepository.save(order);

        // 9. Return order response
        return buildOrderResponse(order, savedItems);
    }

    // UPDATE ORDER STATUS
    @Transactional
    public OrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus newStatus) {

        // 1. Find order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        OrderStatus currentStatus = order.getStatus();

        // 2. Validate status transition
        boolean validTransition =
                (currentStatus == OrderStatus.CREATED &&
                        (newStatus == OrderStatus.PROCESSING ||
                                newStatus == OrderStatus.CANCELLED))
                        ||
                        (currentStatus == OrderStatus.PROCESSING &&
                                (newStatus == OrderStatus.COMPLETED ||
                                        newStatus == OrderStatus.CANCELLED));

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order status transition from "
                            + currentStatus + " to " + newStatus
            );
        }

        // 3. Update status
        order.setStatus(newStatus);

        order = orderRepository.save(order);

        // 4. Retrieve order items
        List<OrderItem> items =
                orderItemRepository.findByOrderOrderId(orderId);

        // 5. Return updated order
        return buildOrderResponse(order, items);
    }

    // GET ALL ORDERS
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        List<Order> orders = orderRepository.findAll();

        List<OrderResponse> responses = new ArrayList<>();

        for (Order order : orders) {

            List<OrderItem> items =
                    orderItemRepository.findByOrderOrderId(
                            order.getOrderId()
                    );

            responses.add(buildOrderResponse(order, items));
        }

        return responses;
    }

    // GET ORDER BY ID
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        List<OrderItem> items =
                orderItemRepository.findByOrderOrderId(orderId);

        return buildOrderResponse(order, items);
    }

    // BUILD COMPLETE ORDER RESPONSE
    private OrderResponse buildOrderResponse(
            Order order,
            List<OrderItem> items) {

        OrderResponse response = new OrderResponse();

        response.setOrderId(order.getOrderId());
        response.setPrescriptionId(order.getPrescriptionId());
        response.setCustomerName(order.getCustomerName());
        response.setCustomerPhone(order.getCustomerPhone());
        response.setOrderDate(order.getOrderDate());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus().name());

        List<OrderItemResponse> itemResponses = new ArrayList<>();

        for (OrderItem item : items) {

            OrderItemResponse itemResponse = new OrderItemResponse();

            itemResponse.setDrugId(item.getDrugId());
            itemResponse.setDrugName(item.getDrugName());

            itemResponse.setDosageInstructions(
                    item.getDosageInstructions()
            );

            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setUnitPrice(item.getUnitPrice());
            itemResponse.setSubtotal(item.getSubtotal());

            itemResponses.add(itemResponse);
        }

        response.setItems(itemResponses);

        return response;
    }
}
