package com.sakila.rental.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/**
 * All fields are optional (partial update): only non-null fields
 * submitted by the administrator are applied to the existing film.
 */
@Data
public class FilmUpdateRequest {
    private String title;
    private String description;
    private Integer releaseYear;

    @Positive(message = "Rental duration must be greater than zero")
    private Integer rentalDuration;

    @DecimalMin(value = "0.0", inclusive = false, message = "Rental rate must be greater than zero")
    private BigDecimal rentalRate;

    private Integer categoryId;
}
