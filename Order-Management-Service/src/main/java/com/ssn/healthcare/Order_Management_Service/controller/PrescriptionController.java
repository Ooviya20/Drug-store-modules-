
package com.ssn.healthcare.Order_Management_Service.controller;

import com.ssn.healthcare.Order_Management_Service.dto.PrescriptionReviewRequest;
import com.ssn.healthcare.Order_Management_Service.entity.Prescription;
import com.ssn.healthcare.Order_Management_Service.service.PrescriptionService;
import com.ssn.healthcare.Order_Management_Service.service.PrescriptionFileService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final PrescriptionFileService fileService;

    // Customer submits prescription
    @PostMapping
    public Prescription submitPrescription(
            @RequestParam("customerName") String customerName,
            @RequestParam("customerPhone") String customerPhone,
            @RequestPart("file") MultipartFile file) {

        String fileName = fileService.uploadPrescription(file);

        Prescription prescription = new Prescription();
        prescription.setCustomerName(customerName);
        prescription.setCustomerPhone(customerPhone);
        prescription.setPrescriptionFile(fileName);

        return prescriptionService.submitPrescription(prescription);
    }

    // Get all prescriptions
    @GetMapping
    public List<Prescription> getAllPrescriptions() {
        return prescriptionService.getAllPrescriptions();
    }

    // Get pending prescriptions
    @GetMapping("/pending")
    public List<Prescription> getPendingPrescriptions() {
        return prescriptionService.getPendingPrescriptions();
    }

    // Get prescription by ID
    @GetMapping("/{id}")
    public Prescription getPrescriptionById(@PathVariable Long id) {
        return prescriptionService.getPrescriptionById(id);
    }

    // Get customer prescriptions
    @GetMapping("/customer/{phone}")
    public List<Prescription> getCustomerPrescriptions(
            @PathVariable String phone) {

        return prescriptionService.getCustomerPrescriptions(phone);
    }

    // Pharmacist reviews prescription
    @PostMapping("/{id}/review")
    public Prescription reviewPrescription(
            @PathVariable Long id,
            @RequestBody PrescriptionReviewRequest request) {

        return prescriptionService.reviewPrescription(id, request);
    }

    // Approve prescription
    @PutMapping("/{id}/approve")
    public Prescription approvePrescription(
            @PathVariable Long id,
            @RequestParam String pharmacistName) {

        return prescriptionService.approvePrescription(
                id, pharmacistName);
    }

    // Reject prescription
    @PutMapping("/{id}/reject")
    public Prescription rejectPrescription(
            @PathVariable Long id,
            @RequestParam String pharmacistName,
            @RequestParam String reason) {

        return prescriptionService.rejectPrescription(
                id, pharmacistName, reason);
    }
}
