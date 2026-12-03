package com.doj0.dto.input;

import java.math.BigDecimal;

import com.doj0.domain.enums.ProductCategory;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor 
public class CreateProductInputDto {

    private String name;
    private String description;
    private BigDecimal price;
    private Integer quantity;
    private Integer reorderThreshold;
    private ProductCategory category;
}
