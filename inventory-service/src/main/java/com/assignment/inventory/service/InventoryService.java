package com.assignment.inventory.service;

import com.assignment.inventory.dto.InventoryUpdateRequest;
import com.assignment.inventory.entity.InventoryBatch;
import com.assignment.inventory.factory.InventoryStrategyFactory;
import com.assignment.inventory.repository.InventoryRepository;
import com.assignment.inventory.strategy.InventoryRetrievalStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository repository;

    private final InventoryStrategyFactory strategyFactory;

    public InventoryService(InventoryRepository repository, InventoryStrategyFactory strategyFactory) {
        this.repository = repository;
        this.strategyFactory = strategyFactory;
    }

    // For seeding data mainly
    public InventoryBatch addBatch(String productId, Integer quantity, LocalDate expiry) {
        return repository.save(new InventoryBatch(null, productId, quantity, expiry));
    }

    public List<InventoryBatch> getInventory(String productId) {
        List<InventoryBatch> batches = repository.findByProductId(productId);
        // Use Factory to determine how to return data
        InventoryRetrievalStrategy strategy = strategyFactory.getStrategy("expiry");
        return strategy.retrieveAndSort(batches);
    }

    @Transactional
    public void updateInventory(InventoryUpdateRequest request) {
        List<InventoryBatch> batches = getInventory(request.getProductId()); // Gets them sorted by expiry (FEFO)

        int quantityNeeded = request.getQuantity();

        // Basic Logic: Deduct from earliest expiring batch first
        for (InventoryBatch batch : batches) {
            if (quantityNeeded <= 0) break;

            if (batch.getQuantity() > 0) {
                if (batch.getQuantity() >= quantityNeeded) {
                    batch.setQuantity(batch.getQuantity() - quantityNeeded);
                    quantityNeeded = 0;
                } else {
                    quantityNeeded -= batch.getQuantity();
                    batch.setQuantity(0);
                }
                repository.save(batch);
            }
        }

        if (quantityNeeded > 0) {
            throw new RuntimeException("Insufficient Stock for Product: " + request.getProductId());
        }
    }
}
