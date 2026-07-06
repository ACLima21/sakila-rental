package com.sakila.rental.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class FilmCreateRequest {

    @NotBlank(message = "Title must not be empty")
    private String title;

    private String description;

    @Min(value = 1900, message = "Release year must be realistic")
    private Integer releaseYear;

    @NotNull(message = "rentalDuration is required")
    @Positive(message = "Rental duration must be greater than zero")
    private Integer rentalDuration;

    @NotNull(message = "rentalRate is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Rental rate must be greater than zero")
    private BigDecimal rentalRate;

    @NotNull(message = "categoryId is required")
    private Integer categoryId;

    @NotNull(message = "initialStock is required")
    @Min(value = 0, message = "initialStock cannot be negative")
    private Integer initialStock;
}
