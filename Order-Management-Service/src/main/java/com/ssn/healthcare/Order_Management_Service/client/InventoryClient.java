
package com.ssn.healthcare.Order_Management_Service.client;

import com.ssn.healthcare.Order_Management_Service.config.FeignClientConfig;
import com.ssn.healthcare.Order_Management_Service.dto.FefoStockOutResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "InventoryService",
        configuration = FeignClientConfig.class
)
public interface InventoryClient {

    @PutMapping("/api/inventory/batches/fefo-stock-out")
    FefoStockOutResponse fefoStockOut(
            @RequestParam("drugId") Long drugId,
            @RequestParam("quantity") Integer quantity
    );
}
