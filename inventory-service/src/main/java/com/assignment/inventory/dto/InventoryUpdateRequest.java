package com.assignment.inventory.dto;

import lombok.Data;

@Data
public class InventoryUpdateRequest {
    private String productId;
    private Integer quantity;
}
