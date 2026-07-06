package com.sakila.rental.exception;

/**
 * Thrown when deleting a category or film would violate referential
 * integrity (e.g. a category still has films, or a film still has
 * inventory). Mapped to HTTP 409. Gives a controlled, friendly message
 * instead of letting a raw PostgreSQL foreign key violation propagate.
 */
public class ResourceInUseException extends RuntimeException {
    public ResourceInUseException(String message) {
        super(message);
    }
}
