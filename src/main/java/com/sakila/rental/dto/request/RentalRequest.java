package com.sakila.rental.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/** Supports renting one movie (a single item) or several movies (a "rental cart") in one request. */
@Data
public class RentalRequest {

    @NotEmpty(message = "At least one item is required")
    @Valid
    private List<RentalItemRequest> items;
}
