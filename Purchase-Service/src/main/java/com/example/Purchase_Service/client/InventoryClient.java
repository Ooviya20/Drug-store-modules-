package com.example.Purchase_Service.client;
import com.example.Purchase_Service.dto.InventoryBatchRequest;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "InventoryService")
public interface InventoryClient {

    @PostMapping("/api/inventory/batches")
    Object addBatch(
            @RequestHeader("Authorization") String authorization,
            @RequestBody InventoryBatchRequest batch
    );
}
