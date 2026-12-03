package com.doj0.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.doj0.domain.model.StockMovement;


public class StockMovementRepository {
    
    private final Map<String, StockMovement> stockMovements;

    public StockMovementRepository() {
        stockMovements = new HashMap<>();
    }

    public List<StockMovement> getAllMovements() {
        return null;
    }

    public Optional<StockMovement> findkMovementById() {
        return null;
    }

    public StockMovement save() {
        return null;
    }

    public StockMovement delete() {
        return null; 
    }
}
