package com.doj0.validation;

import java.math.BigDecimal;

public class Validator {
    protected void validateString(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                fieldName + " cannot be empty/blank"
            );
        }
    }

    protected void validateNonNegative(int value, String fieldName) {
        
        if (value < 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot be negative"
            );
        }
    }

    protected void validateNonNegative(BigDecimal value, String fieldName) {
        
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot be negative"
            );
        }
    }

    
}
