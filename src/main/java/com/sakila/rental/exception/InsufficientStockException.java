package com.sakila.rental.exception;

/** Thrown when the requested rental quantity exceeds available inventory. Mapped to HTTP 409. */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
