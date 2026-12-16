package com.example.Purchase_Service.repository;


import com.example.Purchase_Service.entity.Distributor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistributorRepository
        extends JpaRepository<Distributor, Long> {
}
