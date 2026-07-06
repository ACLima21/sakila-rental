package com.sakila.rental.exception;

/** Thrown when a category, film, user, or rental id does not exist. Mapped to HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
