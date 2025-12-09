package com.assignment.inventory.strategy;

import com.assignment.inventory.entity.InventoryBatch;
import org.springframework.stereotype.Component;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component("expiryStrategy")
public class ExpiryBasedRetrievalStrategy implements InventoryRetrievalStrategy {
    @Override
    public List<InventoryBatch> retrieveAndSort(List<InventoryBatch> batches) {
        return batches.stream()
                .sorted(Comparator.comparing(InventoryBatch::getExpiryDate))
                .collect(Collectors.toList());
    }
}
