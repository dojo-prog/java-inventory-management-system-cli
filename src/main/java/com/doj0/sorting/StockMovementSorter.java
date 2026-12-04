package com.doj0.sorting;

import java.util.Comparator;

import com.doj0.domain.model.StockMovement;

public class StockMovementSorter {

    public static Comparator<StockMovement> BY_TIMESTAMP =
        Comparator.comparing(StockMovement::getTimestamp);
}
