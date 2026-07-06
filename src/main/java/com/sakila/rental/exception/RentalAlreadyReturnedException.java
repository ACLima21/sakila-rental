package com.sakila.rental.exception;

/** Thrown when attempting to return a rental that already has a return_date. Mapped to HTTP 409. */
public class RentalAlreadyReturnedException extends RuntimeException {
    public RentalAlreadyReturnedException(String message) {
        super(message);
    }
}
