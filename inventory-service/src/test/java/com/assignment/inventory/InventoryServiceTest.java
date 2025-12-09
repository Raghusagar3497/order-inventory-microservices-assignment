package com.assignment.inventory;

import com.assignment.inventory.dto.InventoryUpdateRequest;
import com.assignment.inventory.entity.InventoryBatch;
import com.assignment.inventory.repository.InventoryRepository;
import com.assignment.inventory.service.InventoryService;
import com.assignment.inventory.strategy.ExpiryBasedRetrievalStrategy;
import com.assignment.inventory.factory.InventoryStrategyFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class InventoryServiceTest {

    @Test
    public void testUpdateInventory_FEFO() {
        InventoryRepository repo = mock(InventoryRepository.class);
        InventoryStrategyFactory factory = mock(InventoryStrategyFactory.class);
        
        when(factory.getStrategy(any())).thenReturn(new ExpiryBasedRetrievalStrategy());
        
        InventoryService service = new InventoryService(repo, factory);

        InventoryBatch batch1 = new InventoryBatch(1L, "P1", 10, LocalDate.now().plusDays(2));
        InventoryBatch batch2 = new InventoryBatch(2L, "P1", 20, LocalDate.now().plusDays(5));
        
        when(repo.findByProductId("P1")).thenReturn(Arrays.asList(batch1, batch2));

        InventoryUpdateRequest req = new InventoryUpdateRequest();
        req.setProductId("P1");
        req.setQuantity(5);
        
        service.updateInventory(req);
        
        // Should deduct from batch1 because it expires sooner
        Assertions.assertEquals(5, batch1.getQuantity());
        verify(repo, times(1)).save(batch1);
    }
}
