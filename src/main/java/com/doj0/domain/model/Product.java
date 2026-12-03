package com.doj0.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.doj0.domain.enums.ProductCategory;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@AllArgsConstructor 
public class Product {

    private String sku;
    private String name;
    private String description;
    private BigDecimal price;
    private int quantity;
    private int reorderThreshold;
    private ProductCategory category;
    private LocalDateTime createdAt; 
    private LocalDateTime updatedAt;
}
