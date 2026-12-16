
package com.ssn.healthcare.Order_Management_Service.service;

import com.ssn.healthcare.Order_Management_Service.dto.PrescriptionReviewRequest;
import com.ssn.healthcare.Order_Management_Service.entity.*;
import com.ssn.healthcare.Order_Management_Service.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;

    // Submit prescription
    @Transactional
    public Prescription submitPrescription(Prescription prescription) {

        // Validate customer details
        if (prescription.getCustomerName() == null ||
                prescription.getCustomerName().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required");
        }

        if (prescription.getCustomerPhone() == null ||
                prescription.getCustomerPhone().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer phone is required");
        }

        // Prescription waits for pharmacist review
        prescription.setStatus(PrescriptionStatus.PENDING);

        // Pharmacist verification details are initially empty
        prescription.setVerifiedBy(null);
        prescription.setVerifiedAt(null);
        prescription.setRejectionReason(null);

        // Save prescription
        return prescriptionRepository.save(prescription);
    }

    // Get all prescriptions
    public List<Prescription> getAllPrescriptions() {
        return prescriptionRepository.findAll();
    }

    // Get prescription by ID
    public Prescription getPrescriptionById(Long prescriptionId) {
        return prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Prescription not found"));
    }

    // Get pending prescriptions
    public List<Prescription> getPendingPrescriptions() {
        return prescriptionRepository.findByStatus(
                PrescriptionStatus.PENDING);
    }

    // Get customer prescriptions
    public List<Prescription> getCustomerPrescriptions(
            String customerPhone) {
        return prescriptionRepository.findByCustomerPhone(customerPhone);
    }

    // Review prescription by pharmacist
    @Transactional
    public Prescription reviewPrescription(
            Long prescriptionId,
            PrescriptionReviewRequest request) {

        Prescription prescription = getPrescriptionById(prescriptionId);

        // Only pending prescriptions can be reviewed
        if (prescription.getStatus() != PrescriptionStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending prescriptions can be reviewed");
        }

        // Validate doctor details
        if (request.getDoctorName() == null ||
                request.getDoctorName().isBlank()) {
            throw new IllegalArgumentException(
                    "Doctor name is required");
        }

        if (request.getPrescriptionDate() == null) {
            throw new IllegalArgumentException(
                    "Prescription date is required");
        }

        // Validate medicine list
        if (request.getItems() == null ||
                request.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one medicine is required");
        }

        // Update verified prescription details
        prescription.setDoctorName(request.getDoctorName());
        prescription.setDoctorRegistrationNumber(
                request.getDoctorRegistrationNumber());
        prescription.setPrescriptionDate(request.getPrescriptionDate());

        // Create prescription medicine items
        List<PrescriptionItem> items = request.getItems()
                .stream()
                .map(itemRequest -> {

                    if (itemRequest.getDrugId() == null ||
                            itemRequest.getPrescribedQuantity() == null ||
                            itemRequest.getPrescribedQuantity() <= 0) {
                        throw new IllegalArgumentException(
                                "Valid drug ID and quantity are required");
                    }

                    PrescriptionItem item = new PrescriptionItem();

                    item.setDrugId(itemRequest.getDrugId());
                    item.setDosageInstructions(
                            itemRequest.getDosageInstructions());
                    item.setPrescribedQuantity(
                            itemRequest.getPrescribedQuantity());
                    item.setPrescription(prescription);

                    return item;
                })
                .toList();

        prescriptionItemRepository.saveAll(items);

        // Status remains PENDING until pharmacist approves
        return prescriptionRepository.save(prescription);
    }

    // Approve prescription
    public Prescription approvePrescription(
            Long prescriptionId,
            String pharmacistName) {

        Prescription prescription =
                getPrescriptionById(prescriptionId);

        if (prescription.getStatus() != PrescriptionStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending prescriptions can be approved");
        }

        prescription.setStatus(PrescriptionStatus.APPROVED);
        prescription.setVerifiedBy(pharmacistName);
        prescription.setVerifiedAt(LocalDateTime.now());

        return prescriptionRepository.save(prescription);
    }

    // Reject prescription
    public Prescription rejectPrescription(
            Long prescriptionId,
            String pharmacistName,
            String rejectionReason) {

        Prescription prescription =
                getPrescriptionById(prescriptionId);

        if (prescription.getStatus() != PrescriptionStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending prescriptions can be rejected");
        }

        if (rejectionReason == null || rejectionReason.isBlank()) {
            throw new IllegalArgumentException(
                    "Rejection reason is required");
        }

        prescription.setStatus(PrescriptionStatus.REJECTED);
        prescription.setVerifiedBy(pharmacistName);
        prescription.setVerifiedAt(LocalDateTime.now());
        prescription.setRejectionReason(rejectionReason);

        return prescriptionRepository.save(prescription);
    }
}
