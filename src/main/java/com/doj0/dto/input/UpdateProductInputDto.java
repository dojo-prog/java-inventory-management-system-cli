package com.doj0.dto.input;

import java.math.BigDecimal;

import com.doj0.domain.enums.ProductCategory;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class UpdateProductInputDto {
    
    private String name;
    private String description;
    private BigDecimal price;
    private Integer quantity;
    private Integer reorderThreshold;
    private ProductCategory category;
}
