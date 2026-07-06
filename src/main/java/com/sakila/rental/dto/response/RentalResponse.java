package com.sakila.rental.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/** status is always derived: "RENTED" when returnDate is null, "RETURNED" otherwise. */
@Data
public class RentalResponse {
    private Integer rentalId;
    private Integer filmId;
    private String title;
    private Integer inventoryId;
    private LocalDateTime rentalDate;
    private LocalDateTime returnDate;
    private String status;
}
