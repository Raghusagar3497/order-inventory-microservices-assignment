package com.assignment.inventory.strategy;

import com.assignment.inventory.entity.InventoryBatch;
import java.util.List;

public interface InventoryRetrievalStrategy {
    List<InventoryBatch> retrieveAndSort(List<InventoryBatch> batches);
}
