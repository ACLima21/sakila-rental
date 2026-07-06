package com.sakila.rental.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/** Same as RentalResponse but also identifies which user made the rental, for admin queries. */
@Data
public class AdminRentalResponse {
    private Integer rentalId;
    private Integer userId;
    private String username;
    private Integer filmId;
    private String title;
    private Integer inventoryId;
    private LocalDateTime rentalDate;
    private LocalDateTime returnDate;
    private String status;
}
