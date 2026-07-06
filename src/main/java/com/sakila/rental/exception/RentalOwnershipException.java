package com.sakila.rental.exception;

/** Thrown when a user tries to return a rental that belongs to someone else. Mapped to HTTP 403. */
public class RentalOwnershipException extends RuntimeException {
    public RentalOwnershipException(String message) {
        super(message);
    }
}
