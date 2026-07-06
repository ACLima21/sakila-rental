package com.sakila.rental.exception;

/** Thrown for duplicate usernames or duplicate category names. Mapped to HTTP 409. */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
