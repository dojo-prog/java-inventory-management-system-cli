package com.doj0.specification;

import java.time.LocalDateTime;
import java.util.function.Predicate;

import com.doj0.domain.enums.StockMovementType;
import com.doj0.domain.model.StockMovement;

public class StockMovementSpecification {

    public static Predicate<StockMovement> isWithinDays(int days) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(days);
        
        return movement ->
            movement.getTimestamp().isAfter(cutoff);
    }

    public static Predicate<StockMovement> belongsToType(
        StockMovementType type
    ) {
        return movement ->
            movement.getType() == type;
    }
}
