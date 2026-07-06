package com.sakila.rental.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class RentalItemRequest {

    @NotNull(message = "filmId is required")
    private Integer filmId;

    @NotNull(message = "quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;
}
