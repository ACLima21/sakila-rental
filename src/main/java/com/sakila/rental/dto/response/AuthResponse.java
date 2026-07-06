package com.sakila.rental.dto.response;

import lombok.Getter;

/**
 * Returned by /api/auth/register and /api/auth/login.
 * Deliberately contains no password or password hash.
 */
@Getter
public class AuthResponse {
    private final String token;
    private final String username;
    private final String role;
    private final String tokenType = "Bearer";

    public AuthResponse(String token, String username, String role) {
        this.token = token;
        this.username = username;
        this.role = role;
    }
}
