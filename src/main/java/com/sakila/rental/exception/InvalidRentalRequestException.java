package com.sakila.rental.exception;

/**
 * Thrown for malformed rental requests: zero/negative quantity, missing
 * filmId, empty item list, or an inactive user account. Mapped to HTTP 400.
 */
public class InvalidRentalRequestException extends RuntimeException {
    public InvalidRentalRequestException(String message) {
        super(message);
    }
}
