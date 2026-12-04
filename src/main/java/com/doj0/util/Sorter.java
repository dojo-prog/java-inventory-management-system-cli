package com.doj0.util;

import java.util.Comparator;

import com.doj0.domain.enums.SortOrder;

public class Sorter {

    public static <T> Comparator<T> getSorting(
        Comparator<T> sorter, 
        SortOrder order
    ) {
        if (order == null) {
            return sorter;
        }
        
        return order == SortOrder.ASC
            ? sorter
            : sorter.reversed(); 
    }
}
