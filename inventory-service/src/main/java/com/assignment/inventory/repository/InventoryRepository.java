package com.assignment.inventory.repository;

import com.assignment.inventory.entity.InventoryBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryRepository extends JpaRepository<InventoryBatch, Long> {
    List<InventoryBatch> findByProductId(String productId);
}
