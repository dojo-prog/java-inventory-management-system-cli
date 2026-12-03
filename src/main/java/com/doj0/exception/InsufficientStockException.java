package com.doj0.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException() {
        super("Insufficent stock level");
    }

    public InsufficientStockException(String message) {
        super(message);
    }
}
