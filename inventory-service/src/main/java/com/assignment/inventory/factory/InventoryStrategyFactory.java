package com.assignment.inventory.factory;

import com.assignment.inventory.strategy.InventoryRetrievalStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class InventoryStrategyFactory {

    private final Map<String, InventoryRetrievalStrategy> strategies;

    @Autowired
    public InventoryStrategyFactory(Map<String, InventoryRetrievalStrategy> strategies) {
        this.strategies = strategies;
    }

    public InventoryRetrievalStrategy getStrategy(String type) {
        // Defaults to expiry strategy, but extendable
        if ("expiry".equalsIgnoreCase(type)) {
            return strategies.get("expiryStrategy");
        }
        return strategies.get("expiryStrategy");
    }
}
