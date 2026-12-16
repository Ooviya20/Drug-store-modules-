
package com.example.Drug_Information_Service.repository;

import com.example.Drug_Information_Service.entity.Drug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DrugRepository extends JpaRepository<Drug, Long> {

    List<Drug> findByDrugNameContainingIgnoreCase(String drugName);

    boolean existsByDrugNameIgnoreCaseAndDosage(
            String drugName, String dosage);
}
