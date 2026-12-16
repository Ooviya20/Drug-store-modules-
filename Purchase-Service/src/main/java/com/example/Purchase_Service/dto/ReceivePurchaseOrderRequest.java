package com.example.Purchase_Service.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReceivePurchaseOrderRequest {

    private List<ReceiveItemRequest> items;
}
