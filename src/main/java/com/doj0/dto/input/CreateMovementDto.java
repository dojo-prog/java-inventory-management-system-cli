package com.doj0.dto.input;

import com.doj0.domain.enums.StockMovementType;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor 
public class CreateMovementDto {

    private String productSku;
    private StockMovementType type;
    private int quantity;
}
