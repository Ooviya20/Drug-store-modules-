
package com.example.Purchase_Service.controller;

import com.example.Purchase_Service.entity.Distributor;
import com.example.Purchase_Service.service.DistributorService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/distributors")
@RequiredArgsConstructor
public class DistributorController {

    private final DistributorService distributorService;

    // Add Distributor
    @PostMapping
    public ResponseEntity<Distributor> addDistributor(
            @RequestBody Distributor distributor) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(distributorService.addDistributor(distributor));
    }

    @PostMapping("/addall")
    public ResponseEntity<List<Distributor>> addMultipleDistributors(
            @RequestBody List<Distributor> distributors) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(distributorService.addMultipleDistributors(distributors));
    }

    // Get All Distributors
    @GetMapping
    public ResponseEntity<List<Distributor>> getAllDistributors() {

        return ResponseEntity.ok(
                distributorService.getAllDistributors());
    }

    // Get Distributor By ID
    @GetMapping("/{id}")
    public ResponseEntity<Distributor> getDistributorById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                distributorService.getDistributorById(id));
    }

    // Update Distributor
    @PutMapping("/{id}")
    public ResponseEntity<Distributor> updateDistributor(
            @PathVariable Long id,
            @RequestBody Distributor distributor) {

        return ResponseEntity.ok(
                distributorService.updateDistributor(id, distributor));
    }

    // Delete Distributor
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDistributor(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                distributorService.deleteDistributor(id));
    }
}
