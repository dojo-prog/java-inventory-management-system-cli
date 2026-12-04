package com.doj0.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.doj0.domain.enums.ProductCategory;
import com.doj0.domain.enums.SortOrder;
import com.doj0.domain.enums.StockMovementType;
import com.doj0.domain.model.Product;
import com.doj0.dto.input.CreateMovementDto;
import com.doj0.dto.input.CreateProductInputDto;
import com.doj0.dto.input.UpdateProductInputDto;
import com.doj0.exception.DuplicateProductException;
import com.doj0.exception.InsufficientStockException;
import com.doj0.exception.ProductNotFoundException;
import com.doj0.repository.ProductRepository;
import com.doj0.sorting.ProductSorter;
import com.doj0.util.SkuGenerator;
import com.doj0.util.Sorter;
import com.doj0.validation.ProductValidator;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
public class ProductService {

    private final ProductRepository productRepository;
    private final StockMovementService stockMovementService;
    private final ProductValidator productValidator;

    public List<Product> getAllProducts() {
        return productRepository.getAllProducts()
            .stream()
            .sorted(ProductSorter.BY_CREATED_AT.reversed())
            .toList();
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

    public List<Product> getProductSortedByName(SortOrder order) {

        Comparator<Product> sorting = Sorter.getSorting(
            ProductSorter.BY_NAME,
             order
        );

        return productRepository.getAllProducts()
            .stream()
            .sorted(sorting)
            .toList();
    } 

    public List<Product> getProductSortedByPrice(SortOrder order) {
        Comparator<Product> sorting = Sorter.getSorting(
            ProductSorter.BY_PRICE,
            order
        );

        return productRepository.getAllProducts()
            .stream()
            .sorted(sorting)
            .toList();
    }

    public List<Product> getProductSortedByQuantity(SortOrder order) {
        Comparator<Product> sorting = Sorter.getSorting(
            ProductSorter.BY_QUANTITY,
            order
        );

        return productRepository.getAllProducts()
            .stream()
            .sorted(sorting)
            .toList();
    }

    public List<Product> getProductSortedByCreatedAt(SortOrder order) {
        Comparator<Product> sorting = Sorter.getSorting(
            ProductSorter.BY_CREATED_AT,
            order
        );

        return productRepository.getAllProducts()
            .stream()
            .sorted(sorting)
            .toList();
    }

    public Product createProduct(CreateProductInputDto dto) {
        productValidator.validateCreateProduct(dto);

        if (
            productRepository.existsByNameAndCategory(
                dto.getName().trim(), 
                dto.getCategory()
            )
        ) {
            throw new DuplicateProductException();
        } 

        Product newProduct = new Product(
            generateProductSku(dto.getName()), 
            dto.getName().trim(),
            dto.getDescription() == null || 
                dto.getDescription().isBlank()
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

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            product.setDescription(dto.getDescription());
        }

        if (dto.getPrice() != null) {
            product.setPrice(dto.getPrice());
        }

        if (
            dto.getQuantity() != null &&
            product.getQuantity() != dto.getQuantity()
        ) {
            StockMovementType type = product.getQuantity() < dto.getQuantity()
                ? StockMovementType.STOCK_IN
                : StockMovementType.STOCK_OUT;
                
            int quantity = product.getQuantity() < dto.getQuantity()
                ? dto.getQuantity() - product.getQuantity()
                : product.getQuantity() - dto.getQuantity();

            stockMovementService.createMovement(
                new CreateMovementDto(
                    sku, 
                    type,
                    quantity
                )
            );

            product.setQuantity(dto.getQuantity());
        }

        if (dto.getReorderThreshold() != null) {
            product.setReorderThreshold(dto.getReorderThreshold());
        }

        if (newCategory != null) {
            product.setCategory(newCategory);
        }

        product.setUpdatedAt(LocalDateTime.now());

        return productRepository.save(product);
    } 

    public Product addProductQuantity(String sku, int quantity) {
        Product product = productRepository.findProductBySku(sku)
            .orElseThrow(() -> 
                new ProductNotFoundException()
            );
        
        productValidator.validateUpdateStockQuantity(quantity);

        int newQuantity = product.getQuantity() + quantity;

        product.setQuantity(newQuantity);
        stockMovementService.createMovement(
            new CreateMovementDto(
                sku, 
                StockMovementType.STOCK_IN, 
                quantity
            )
        );

        return productRepository.save(product);
    }

    public Product reduceProductQuantity(String sku, int quantity) {
        Product product = productRepository.findProductBySku(sku)
            .orElseThrow(() -> 
                new ProductNotFoundException()
            );
        
        productValidator.validateUpdateStockQuantity(quantity);

        int newQuantity = product.getQuantity() - quantity;

        if (newQuantity < 0) {
            throw new InsufficientStockException();
        }

        product.setQuantity(newQuantity);
        stockMovementService.createMovement(
            new CreateMovementDto(
                sku, 
                StockMovementType.STOCK_OUT, 
                quantity
            )
        );

        return productRepository.save(product);
    }

    public void deleteProduct(String sku) {
        if (productRepository.delete(sku) == null) {
            throw new ProductNotFoundException();
        }
    }
    
    // Reports Based

    public BigDecimal getTotalInventoryValue() {
        
        return productRepository.getAllProducts()
            .stream()
            .map(p ->
                p.getPrice().multiply(
                    BigDecimal.valueOf(p.getQuantity())
                )
            )
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public long getProductCount() {
        return productRepository.getAllProducts()
            .stream()
            .count();
    }

    public long getTotalStockQuantity() {
        return productRepository.getAllProducts()
            .stream()
            .mapToLong(Product::getQuantity)
            .sum();
    }

    public Map<ProductCategory, Long> getProductCountByCategory() {
        return productRepository.getAllProducts()
            .stream()
            .collect(Collectors.groupingBy(
                Product::getCategory,
                Collectors.counting()
            ));
    }

    public Map<ProductCategory, BigDecimal> getInventoryValueByCategory() {
        return productRepository.getAllProducts()
            .stream()
            .collect(Collectors.groupingBy(
                Product::getCategory,
                Collectors.reducing(
                    BigDecimal.ZERO,
                    p -> p.getPrice().multiply(
                        BigDecimal.valueOf(p.getQuantity())
                    ),
                    BigDecimal::add
                )
            ));
    }    

    // Helper

    public String generateProductSku(String name) {
        String sku = SkuGenerator.generateSku(name);
        int count = 1;

        while (productRepository.existsBySku(sku)) {
            sku += String.format("-%02d", count);
            count++;
        }
        
        return sku;
    } 
}
