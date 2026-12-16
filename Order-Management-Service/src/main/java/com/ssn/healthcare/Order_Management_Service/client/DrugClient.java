package com.ssn.healthcare.Order_Management_Service.client;

import com.ssn.healthcare.Order_Management_Service.config.FeignClientConfig;
import com.ssn.healthcare.Order_Management_Service.dto.DrugResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "Drug-Information-Service",
        configuration = FeignClientConfig.class
)
public interface DrugClient {

    @GetMapping("/api/drugs/{drugId}")
    DrugResponse getDrugById(@PathVariable("drugId") Long drugId);
}