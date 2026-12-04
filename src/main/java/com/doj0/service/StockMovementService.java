package com.doj0.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import com.doj0.domain.enums.SortOrder;
import com.doj0.domain.enums.StockMovementType;
import com.doj0.domain.model.StockMovement;
import com.doj0.dto.input.CreateMovementDto;
import com.doj0.exception.StockMovementNotFoundException;
import com.doj0.repository.StockMovementRepository;
import com.doj0.sorting.StockMovementSorter;
import com.doj0.util.Sorter;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
public class StockMovementService {

    private final StockMovementRepository movementRepository;

    public List<StockMovement> getAllMovements() {
        return  movementRepository.getAllMovements()
            .stream()
            .sorted(StockMovementSorter.BY_TIMESTAMP)
            .toList();
    }

    public List<StockMovement> getMovementsByTimestamp(SortOrder order) {
        Comparator<StockMovement> sorting = Sorter.getSorting(
            StockMovementSorter.BY_TIMESTAMP,
            order 
        );
        
        return movementRepository.getAllMovements()
            .stream()
            .sorted(sorting)
            .toList();
    }

    public List<StockMovement> getProductMovementHistory(String sku) {
        return getAllMovements().stream()
            .filter(sm -> 
                sm.getProductSku().equals(sku)
            )
            .sorted(StockMovementSorter.BY_TIMESTAMP)
            .toList();
    }

    public List<StockMovement> getMovementsByPastDays(int days) {
        return movementRepository.getMovementByPastDays(days);
    }

    public List<StockMovement> getMovementsByType(StockMovementType type) {
        return movementRepository.getMovementsByType(type);
    }

    public StockMovement getMovementById(String movementId) {
        return movementRepository.findMovementById(movementId)
            .orElseThrow(() -> 
                new StockMovementNotFoundException()
            );
    }

    public StockMovement createMovement(CreateMovementDto dto) {

        return movementRepository.save(
            new StockMovement(
                generateMovementId(), 
                dto.getProductSku(), 
                dto.getType(), 
                dto.getQuantity(), 
                LocalDateTime.now(), 
                null
            )
        );
    }

    // Helpers
    
    private String generateMovementId() {
        long nextCount = movementRepository.getTotalCount() + 1;
        return String.format("MVNT-%05d", nextCount);
    }
}
