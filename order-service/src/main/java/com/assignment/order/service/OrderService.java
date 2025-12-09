package com.assignment.order.service;

import com.assignment.order.client.InventoryClient;
import com.assignment.order.dto.OrderRequest;
import com.assignment.order.entity.Order;
import com.assignment.order.repository.OrderRepository;
import com.assignment.order.exception.InsufficientStockException; // <-- Ensure this is imported
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final InventoryClient inventoryClient;

    public OrderService(OrderRepository repository, InventoryClient inventoryClient) {
        this.repository = repository;
        this.inventoryClient = inventoryClient;
    }

    public Order placeOrder(OrderRequest request) {

        try {
            // This will either return TRUE on success, or throw InsufficientStockException (400)
            // or throw RuntimeException (503) due to the fallback.
            boolean inventoryUpdated = inventoryClient.updateInventory(request.getProductId(), request.getQuantity());

            // If the call did not throw but returned false, treat as technical failure
            if (!inventoryUpdated) {
                throw new RuntimeException("Inventory service is currently unavailable");
            }

            // SUCCESS: Inventory updated without error
            Order order = Order.builder()
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .orderDate(LocalDateTime.now())
                    .status("CONFIRMED")
                    .build();

            return repository.save(order);

        } catch (InsufficientStockException e) {
            // BUSINESS FAILURE (400): OrderService handles saving the failed order status
            Order failedOrder = Order.builder()
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .orderDate(LocalDateTime.now())
                    .status("FAILED")
                    .build();
            repository.save(failedOrder);
            throw e; // Propagate 400 back to ControllerAdvice
        } catch (RuntimeException e) {
            // TECHNICAL FAILURE (503): Catch the exception thrown by the fallback and save the failed status.
            // We only save the failed status here because the original call failed.
            Order failedOrder = Order.builder()
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .orderDate(LocalDateTime.now())
                    .status("FAILED")
                    .build();
            repository.save(failedOrder);
            throw e; // Propagate 503 back to ControllerAdvice
        }
    }
}