package com.example.Purchase_Service.service;

import com.example.Purchase_Service.entity.Distributor;
import com.example.Purchase_Service.repository.DistributorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DistributorService {

    private final DistributorRepository distributorRepository;

    // Add Distributor
    public Distributor addDistributor(Distributor distributor) {
        return distributorRepository.save(distributor);
    }
    //Add Multiple Distributor
    public List<Distributor> addMultipleDistributors(List<Distributor> distributors) {
        return distributorRepository.saveAll(distributors);
    }

    // Get All Distributors
    public List<Distributor> getAllDistributors() {
        return distributorRepository.findAll();
    }

    // Get Distributor By ID
    public Distributor getDistributorById(Long id) {
        return distributorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Distributor not found with ID: " + id));
    }

    // Update Distributor
    public Distributor updateDistributor(Long id, Distributor updatedDistributor) {

        Distributor existing = getDistributorById(id);

        existing.setDistributorName(updatedDistributor.getDistributorName());
        existing.setContactPerson(updatedDistributor.getContactPerson());
        existing.setEmail(updatedDistributor.getEmail());
        existing.setPhoneNumber(updatedDistributor.getPhoneNumber());
        existing.setAddress(updatedDistributor.getAddress());
        existing.setLicenseNumber(updatedDistributor.getLicenseNumber());
        existing.setStatus(updatedDistributor.getStatus());

        return distributorRepository.save(existing);
    }

    // Delete Distributor
    public String deleteDistributor(Long id) {

        Distributor existing = getDistributorById(id);

        distributorRepository.delete(existing);

        return "Distributor deleted successfully";
    }
}
