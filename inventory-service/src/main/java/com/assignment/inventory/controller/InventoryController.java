package com.assignment.inventory.controller;

import com.assignment.inventory.dto.InventoryUpdateRequest;
import com.assignment.inventory.entity.InventoryBatch;
import com.assignment.inventory.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("api/v1.0/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<List<InventoryBatch>> getInventory(@PathVariable String productId) {
        return ResponseEntity.ok(service.getInventory(productId));
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateInventory(@RequestBody InventoryUpdateRequest request) {
        try {
            service.updateInventory(request);
            return ResponseEntity.ok("Inventory Updated");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Endpoint to help with testing/seeding
    @PostMapping("/add")
    public ResponseEntity<InventoryBatch> addBatch(@RequestParam String productId, @RequestParam int qty, @RequestParam String expiry) {
        return ResponseEntity.ok(service.addBatch(productId, qty, LocalDate.parse(expiry)));
    }
}
