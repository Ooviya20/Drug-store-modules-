
package com.example.Drug_Information_Service.service;

import com.example.Drug_Information_Service.entity.Drug;
import com.example.Drug_Information_Service.repository.DrugRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DrugService {

    private final DrugRepository drugRepository;

    // Validate selling price
    private void validateSellingPrice(BigDecimal sellingPrice) {
        if (sellingPrice == null ||
                sellingPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Selling price must be greater than zero");
        }
    }

    // Add new drug
    public Drug addDrug(Drug drug) {

        if (drugRepository.existsByDrugNameIgnoreCaseAndDosage(
                drug.getDrugName(), drug.getDosage())) {

            throw new IllegalArgumentException(
                    "Drug with same name and dosage already exists");
        }

        validateSellingPrice(drug.getSellingPrice());

        return drugRepository.save(drug);
    }

    // Get all drugs
    public List<Drug> getAllDrugs() {
        return drugRepository.findAll();
    }

    // Get drug by ID
    public Drug getDrugById(Long drugId) {
        return drugRepository.findById(drugId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Drug not found with ID: " + drugId
                        )
                );
    }

    // Search drugs by name
    public List<Drug> searchDrugs(String drugName) {
        return drugRepository
                .findByDrugNameContainingIgnoreCase(drugName);
    }

    // Update drug
    public Drug updateDrug(Long drugId, Drug updatedDrug) {

        Drug existingDrug = getDrugById(drugId);

        validateSellingPrice(updatedDrug.getSellingPrice());

        existingDrug.setDrugName(updatedDrug.getDrugName());
        existingDrug.setComposition(updatedDrug.getComposition());
        existingDrug.setDosage(updatedDrug.getDosage());
        existingDrug.setManufacturer(updatedDrug.getManufacturer());
        existingDrug.setDescription(updatedDrug.getDescription());
        existingDrug.setSellingPrice(updatedDrug.getSellingPrice());

        return drugRepository.save(existingDrug);
    }

    // Delete drug
    public void deleteDrug(Long drugId) {
        Drug drug = getDrugById(drugId);
        drugRepository.delete(drug);
    }

    // Add multiple drugs
    public List<Drug> addMultipleDrugs(List<Drug> drugs) {

        drugs.forEach(drug ->
                validateSellingPrice(drug.getSellingPrice()));

        return drugRepository.saveAll(drugs);
    }
}
