package com.doj0.service;

import java.time.LocalDateTime;
import java.util.List;

import com.doj0.domain.enums.ProductCategory;
import com.doj0.domain.model.Product;
import com.doj0.dto.input.CreateProductInputDto;
import com.doj0.dto.input.UpdateProductInputDto;
import com.doj0.exception.DuplicateProductException;
import com.doj0.exception.ProductNotFoundException;
import com.doj0.repository.ProductRepository;
import com.doj0.util.SkuGenerator;
import com.doj0.validation.ProductValidator;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductValidator productValidator;

    public List<Product> getAllProducts() {
        return productRepository.getAllProducts();
    }

    public List<Product> getProductsByCategory(
        ProductCategory productCategory
    ) {
        productValidator.validateProductCategory(
            productCategory.toString()
        );

        return productRepository.getProductsByCategory(productCategory);
    }

    public List<Product> getLowStockProducts() {
        return productRepository.getLowStockProducts();
    }

    public List<Product> getOutOfStockProducts() {
        return productRepository.getOutOfStockProducts();
    }

    public Product getProductBySku(String sku) {
        return productRepository.findProductBySku(sku)
            .orElseThrow(() -> 
                new ProductNotFoundException()
            );
    }

    public Product createProduct(CreateProductInputDto dto) {
        productValidator.validateCreateProduct(dto);

        if (
            productRepository.existsByNameAndCategory(
                dto.getName(), 
                dto.getCategory()
            )
        ) {
            throw new DuplicateProductException();
        }

        Product newProduct = new Product(
            generateProductSku(dto.getName()), 
            dto.getName().trim(),
            dto.getDescription().length() == 0 
                ? null 
                : dto.getDescription().trim(),
            dto.getPrice(),
            dto.getQuantity(),
            dto.getReorderThreshold(),
            dto.getCategory(),
            LocalDateTime.now(),
            null
        );

        return productRepository.save(newProduct);
    }

    public Product updateProduct(
        String sku, 
        UpdateProductInputDto dto
    ) {
        Product product = productRepository.findProductBySku(sku)
            .orElseThrow(() -> 
                new ProductNotFoundException()
            );

        productValidator.validateUpdateProduct(dto);

        String newName = dto.getName() != null 
            ? dto.getName().trim()
            : null;

        ProductCategory newCategory = dto.getCategory() != null
            ? dto.getCategory()
            : null; 

        if (productRepository.existsByNameAndCategoryAndSkuNot(
                newName, 
                newCategory, 
                product.getSku()
            )
        ) {
            throw new DuplicateProductException();
        }

        if (newName != null) {
            product.setName(newName);
        }

        if (dto.getDescription() != null || !dto.getDescription().isBlank()) {
            product.setDescription(dto.getDescription());
        }

        if (dto.getPrice() != null) {
            product.setPrice(dto.getPrice());
        }

        if (dto.getQuantity() != null) {
            // TODO call createStockMovement

            product.setQuantity(dto.getQuantity());
        }

        if (dto.getReorderThreshold() != null) {
            product.setReorderThreshold(dto.getReorderThreshold());
        }

        if (newCategory != null) {
            product.setCategory(newCategory);
        }

        return productRepository.save(product);
    } 

    public Product updateProductQuantity(String sku, int newQuantity) {
        Product product = productRepository.findProductBySku(sku)
            .orElseThrow(() -> 
                new ProductNotFoundException()
            );
        
        productValidator.validateUpdateStockQuantity(newQuantity);

        if (product.getQuantity() == newQuantity) {
            throw new IllegalArgumentException(
                "Product quantity is already set to " + 
                newQuantity
            );
        }

        product.setQuantity(newQuantity);

        // TODO call createStockMovement

        return productRepository.save(product);
    }

    public void deleteProduct(String sku) {
        if (productRepository.delete(sku) == null) {
            throw new ProductNotFoundException();
        }
    }
    
    // Helper

    public String generateProductSku(String name) {
        String sku = SkuGenerator.generateSku(name);
        int count = 1;

        while (productRepository.existsBySku(sku)) {
            sku += String.format("-%2d", count);
            count++;
        }
        
        return sku;
    } 
}
