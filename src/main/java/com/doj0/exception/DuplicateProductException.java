package com.doj0.exception;

public class DuplicateProductException extends RuntimeException {
    
    public DuplicateProductException() {
        super(
            "A product with this name already exists in this category"
        );
    }

    public DuplicateProductException(String message) {
        super(message);
    }
    
}
