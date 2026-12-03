package com.doj0.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.doj0.domain.enums.ProductCategory;
import com.doj0.domain.model.Product;
import com.doj0.specification.ProductSpecification;

public class ProductRepository {

    private final Map<String, Product> products;

    public ProductRepository() {
        products = new HashMap<>();
    }

    public List<Product> getAllProducts() {
        return products.values().stream()
            .toList();
    }

    public List<Product> getProductsByCategory(
        ProductCategory pc
    ) {
        return products.values().stream()
            .filter(ProductSpecification.belongsToCategory(pc))
            .toList();
    }

    public List<Product> getLowStockProducts() {
        return products.values().stream()
            .filter(ProductSpecification.isLowStock())
            .toList();
    };

    public List<Product> getOutOfStockProducts() {
        return products.values().stream()
            .filter(ProductSpecification.isOutOfStock())
            .toList();
    }

    public Optional<Product> findProductBySku(String sku) {
        return Optional.ofNullable(products.get(sku));
    }

    public Product save(Product product) {
        return products.put(product.getSku(), product);
    }

    public Product delete(String sku) {
        return products.remove(sku); 
    }

    public boolean existsBySku(String sku) {
        return products.values().stream()
            .anyMatch(ProductSpecification.skuExists(sku));
    }

    public boolean existsByNameAndCategory(String name, ProductCategory pc) {
        return products.values().stream()
            .anyMatch(
                ProductSpecification.nameAndCategoryExists(name, pc)
            );
    }

    public boolean existsByNameAndCategoryAndSkuNot(
        String name, 
        ProductCategory pc, 
        String sku
    ) {
        return products.values().stream()
            .anyMatch(
                ProductSpecification.nameAndCategoryExistsAndSkuNot(
                    name, 
                    pc,
                    sku
                )
            );
    }
}
