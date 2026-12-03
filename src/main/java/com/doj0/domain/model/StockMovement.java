package com.doj0.domain.model;

import java.time.LocalDateTime;

import com.doj0.domain.enums.StockMovementType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@AllArgsConstructor 
public class StockMovement {

    private String movementId;
    private String productSku;
    private StockMovementType type;
    private int quantity;
    private LocalDateTime timestamp;
    private String remarks;
}
