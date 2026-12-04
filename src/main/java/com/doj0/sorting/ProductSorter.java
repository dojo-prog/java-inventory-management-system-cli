package com.doj0.sorting;

import java.util.Comparator;

import com.doj0.domain.model.Product;

public class ProductSorter {

    public static final Comparator<Product> BY_NAME =
        Comparator.comparing(Product::getName);

    public static final Comparator<Product> BY_CREATED_AT = 
        Comparator.comparing(Product::getCreatedAt);

    public static final Comparator<Product> BY_QUANTITY = 
        Comparator.comparing(Product::getQuantity);

    public static final Comparator<Product> BY_PRICE = 
        Comparator.comparing(Product::getPrice);
}
