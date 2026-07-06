package com.sakila.rental.dto.response;

import lombok.Data;

import java.math.BigDecimal;

/**
 * totalStock / rentedStock / availableStock are always computed on the
 * fly from the inventory + rental tables - never from a manually edited
 * numeric field - so they can never drift out of sync with reality.
 */
@Data
public class FilmResponse {
    private Integer filmId;
    private String title;
    private String description;
    private Integer releaseYear;
    private Integer rentalDuration;
    private String category;
    private BigDecimal rentalRate;
    private long totalStock;
    private long rentedStock;
    private long availableStock;
}
