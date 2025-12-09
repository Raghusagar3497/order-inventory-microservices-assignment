package com.assignment.order;

import com.assignment.order.client.InventoryClient;
import com.assignment.order.dto.OrderRequest;
import com.assignment.order.entity.Order;
import com.assignment.order.repository.OrderRepository;
import com.assignment.order.service.OrderService;
import com.assignment.order.exception.InsufficientStockException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

public class OrderServiceTest {

    // Test case 1: Stock update succeeds (No change needed)
    @Test
    public void testPlaceOrder_Success() {
        OrderRepository repo = mock(OrderRepository.class);
        InventoryClient client = mock(InventoryClient.class);
        OrderService service = new OrderService(repo, client);

        when(client.updateInventory("P1", 10)).thenReturn(true);
        when(repo.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        OrderRequest req = new OrderRequest();
        req.setProductId("P1");
        req.setQuantity(10);

        Order result = service.placeOrder(req);
        // Assert that the status is confirmed
        Assertions.assertEquals("CONFIRMED", result.getStatus());
        // Verify that repo.save was called (optional but good practice)
        verify(repo, times(1)).save(any(Order.class));
    }

    // Test case 2: Corrected to expect the RuntimeException
    @Test
    public void testPlaceOrder_FailedStock_ThrowsException() {
        OrderRepository repo = mock(OrderRepository.class);
        InventoryClient client = mock(InventoryClient.class);
        OrderService service = new OrderService(repo, client);

        when(client.updateInventory("P1", 10)).thenReturn(false);
        // Mock save for the failed order path (it should be called inside the service before throwing)
        when(repo.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        OrderRequest req = new OrderRequest();
        req.setProductId("P1");
        req.setQuantity(10);

        // ACT & ASSERT: Expect the RuntimeException when the service is called
        RuntimeException thrown = Assertions.assertThrows(
                RuntimeException.class,
                () -> {
                    service.placeOrder(req);
                },
                "Expected RuntimeException to be thrown when inventory update returns false."
        );

        // Assert on the exception message to confirm it's the right failure
        Assertions.assertTrue(thrown.getMessage().contains("Inventory service is currently unavailable"));

        // Verify that the failed order was saved to the repository exactly once
        verify(repo, times(1)).save(any(Order.class));
    }

    // Test case 3: Business failure path throws InsufficientStockException and saves FAILED order
    @Test
    public void testPlaceOrder_InsufficientStock_ThrowsBusinessException() {
        OrderRepository repo = mock(OrderRepository.class);
        InventoryClient client = mock(InventoryClient.class);
        OrderService service = new OrderService(repo, client);

        // Arrange: inventory client raises business exception
        when(client.updateInventory("P1", 10)).thenThrow(new InsufficientStockException("not enough"));
        when(repo.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        OrderRequest req = new OrderRequest();
        req.setProductId("P1");
        req.setQuantity(10);

        InsufficientStockException thrown = Assertions.assertThrows(
                InsufficientStockException.class,
                () -> service.placeOrder(req)
        );

        Assertions.assertTrue(thrown.getMessage().contains("not enough"));
        // FAILED order should be persisted
        verify(repo, times(1)).save(any(Order.class));
    }
}