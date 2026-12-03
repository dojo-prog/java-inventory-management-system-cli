package com.doj0.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.doj0.domain.model.Product;

public class ProductRepository {

    private final Map<String, Product> products;

    public ProductRepository() {
        products = new HashMap<>();
    }

    public List<Product> getAllProducts() {
        return null;
    }

    public List<Product> getLowStockProducts() {
        return null; 
    };

    public Optional<Product> findProductBySku() {
        return null;
    }

    public Product save() {
        return null;
    }

    public Product delete() {
        return null; 
    }
}
