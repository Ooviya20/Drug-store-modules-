
package com.example.Drug_Information_Service.controller;

import com.example.Drug_Information_Service.entity.Drug;
import com.example.Drug_Information_Service.service.DrugService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drugs")
@RequiredArgsConstructor
public class DrugController {

    private final DrugService drugService;

    // Add new drug
    @PostMapping
    public Drug addDrug(@RequestBody Drug drug) {
        return drugService.addDrug(drug);
    }

    // Get all drugs
    @GetMapping
    public List<Drug> getAllDrugs() {
        return drugService.getAllDrugs();
    }

    // Get drug by ID
    @GetMapping("/{drugId}")
    public Drug getDrugById(@PathVariable Long drugId) {
        return drugService.getDrugById(drugId);
    }

    // Search drugs by name
    @GetMapping("/search")
    public List<Drug> searchDrugs(@RequestParam String name) {
        return drugService.searchDrugs(name);
    }

    // Update drug
    @PutMapping("/{drugId}")
    public Drug updateDrug(
            @PathVariable Long drugId,
            @RequestBody Drug drug) {
        return drugService.updateDrug(drugId, drug);
    }

    // Add multiple drugs
    @PostMapping("/addall")
    public List<Drug> addMultipleDrugs(@RequestBody List<Drug> drugs) {
        return drugService.addMultipleDrugs(drugs);
    }

    // Delete drug
    @DeleteMapping("/{drugId}")
    public String deleteDrug(@PathVariable Long drugId) {
        drugService.deleteDrug(drugId);
        return "Drug deleted successfully";
    }
}
