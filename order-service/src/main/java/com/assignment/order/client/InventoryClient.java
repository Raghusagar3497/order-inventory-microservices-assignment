package com.assignment.order.client;

import com.assignment.order.exception.InsufficientStockException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class InventoryClient {

    private final WebClient webClient;

    public InventoryClient(WebClient inventoryWebClient) {
        this.webClient = inventoryWebClient;
    }

    record InventoryUpdatePayload(String productId, Integer quantity) {}

    @CircuitBreaker(name = "inventoryServiceBreaker", fallbackMethod = "updateInventoryFallback")
    public boolean updateInventory(String productId, Integer quantity) {

        try {
            webClient.post()
                    .uri("/api/v1.0/inventory/update")
                    .bodyValue(new InventoryUpdatePayload(productId, quantity))
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            return true;    

        } catch (WebClientResponseException e) {
            // 4xx -> business error -> throw business exception so the breaker can be configured to ignore it
            if (e.getStatusCode().is4xxClientError()) {
                throw new InsufficientStockException(
                        "Requested quantity is not available in stock for product: " + productId);
            }
            // 5xx or other HTTP errors -> technical error and counts as failure
            throw new RuntimeException("Remote inventory error: " + e.getStatusCode(), e);
        } catch (Exception e) {
            // network / timeout / other errors -> counts as failure
            throw new RuntimeException("Inventory update failed.", e);
        }
    }


    public boolean updateInventoryFallback(String productId, Integer quantity, Throwable t) {
        // If the failure was actually a business error, surface it so we return 400
        if (t instanceof InsufficientStockException || (t.getCause() instanceof InsufficientStockException)) {
            throw (t instanceof InsufficientStockException)
                    ? (InsufficientStockException) t
                    : (InsufficientStockException) t.getCause();
        }

        // Otherwise treat as technical (includes circuit open)
        throw new RuntimeException("Inventory service is currently unavailable", t);
    }
}
