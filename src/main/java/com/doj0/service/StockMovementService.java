package com.doj0.service;

import java.util.List;

import com.doj0.domain.model.StockMovement;
import com.doj0.repository.StockMovementRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
public class StockMovementService {

    private final StockMovementRepository movementRepository;

    public List<StockMovement> getAllMovements() {}
    public List<StockMovement> getMovementsByPastDays() {}
    public List<StockMovement> getMovementsByType() {}
    public StockMovement getMovementById() {}
    public StockMovement createMovement() {}

    // Helpers
    
    private String generateMovementId() {}
}
