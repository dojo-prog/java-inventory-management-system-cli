package com.doj0.specification;

import java.util.function.Predicate;

import com.doj0.domain.enums.ProductCategory;
import com.doj0.domain.model.Product;

public class ProductSpecification {

    public static Predicate<Product> isLowStock() {
        return product -> 
            product.getQuantity() <= product.getReorderThreshold();
    }

    public static Predicate<Product> isOutOfStock() {
        return product -> 
            product.getQuantity() == 0;
    }
    
    public static Predicate<Product> belongsToCategory(
        ProductCategory pc
    ) {
        return product ->
            product.getCategory() == pc;
    }

    public static Predicate<Product> skuExists(String sku) {
        return product ->
            product.getSku().equalsIgnoreCase(sku);
    }

    public static Predicate<Product> nameAndCategoryExists(
        String name, 
        ProductCategory category
    ) {
        return product ->
            product.getName().equalsIgnoreCase(name) &&
            product.getCategory() == category;
    }

    public static Predicate<Product> nameAndCategoryExistsAndSkuNot(
        String name, 
        ProductCategory category,
        String sku
    ) {
        return product ->
            product.getName().equalsIgnoreCase(name) &&
            product.getCategory() == category && 
            !product.getSku().equals(sku);
    }
}
