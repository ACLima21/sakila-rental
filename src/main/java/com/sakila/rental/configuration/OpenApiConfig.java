package com.sakila.rental.configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the "bearerAuth" security scheme so Swagger UI shows an
 * "Authorize" button where the evaluator can paste the JWT returned by
 * POST /api/auth/login, after which every @SecurityRequirement-annotated
 * endpoint is called with the Authorization header automatically attached.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Sakila Movie Rental API",
        version = "1.0.0",
        description = "REST API for managing categories, films, inventory, rentals and returns. " +
                "Built with Spring Boot, Spring Data JPA, Spring Security and PostgreSQL " +
                "(Sakila database adapted). Register a user, log in, click Authorize and paste " +
                "the returned token as 'Bearer <token>' to test protected endpoints."
))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}
