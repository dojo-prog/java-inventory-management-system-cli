package com.doj0.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.doj0.domain.enums.StockMovementType;
import com.doj0.domain.model.StockMovement;
import com.doj0.specification.StockMovementSpecification;


public class StockMovementRepository {
    
    private final Map<String, StockMovement> stockMovements;

    public StockMovementRepository() {
        stockMovements = new HashMap<>();
    }

    public List<StockMovement> getAllMovements() {
        return stockMovements.values().stream()
            .toList();
    }

    public List<StockMovement> getMovementByPastDays(int days) {
        return stockMovements.values().stream()
            .filter(
                StockMovementSpecification.isWithinDays(days)
            )
            .toList();
    }

    public List<StockMovement> getMovementsByType(
        StockMovementType type
    ) {
        return stockMovements.values().stream()
            .filter(StockMovementSpecification.belongsToType(type))
            .toList();
    }

    public Optional<StockMovement> findMovementById(String movementId) {
        return Optional.ofNullable(stockMovements.get(movementId));    
    }

    public StockMovement save(StockMovement movement) {
        return stockMovements.put(movement.getMovementId(), movement);
    }

    public StockMovement delete(String movementId) {
        return stockMovements.remove(movementId);
    }

    public long getTotalCount() {
        return stockMovements.values().stream()
            .count();
    }
}
