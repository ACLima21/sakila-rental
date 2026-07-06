package com.sakila.rental.mapper;

import com.sakila.rental.dto.response.AdminRentalResponse;
import com.sakila.rental.dto.response.RentalResponse;
import com.sakila.rental.entity.Rental;
import org.springframework.stereotype.Component;

@Component
public class RentalMapper {

    public RentalResponse toResponse(Rental rental, String title) {
        RentalResponse response = new RentalResponse();
        response.setRentalId(rental.getRentalId());
        response.setFilmId(rental.getInventory().getFilm().getFilmId());
        response.setTitle(title);
        response.setInventoryId(rental.getInventory().getInventoryId());
        response.setRentalDate(rental.getRentalDate());
        response.setReturnDate(rental.getReturnDate());
        response.setStatus(rental.getReturnDate() == null ? "RENTED" : "RETURNED");
        return response;
    }

    public AdminRentalResponse toAdminResponse(Rental rental) {
        AdminRentalResponse response = new AdminRentalResponse();
        response.setRentalId(rental.getRentalId());
        response.setUserId(rental.getUser().getUserId());
        response.setUsername(rental.getUser().getUsername());
        response.setFilmId(rental.getInventory().getFilm().getFilmId());
        response.setTitle(rental.getInventory().getFilm().getTitle());
        response.setInventoryId(rental.getInventory().getInventoryId());
        response.setRentalDate(rental.getRentalDate());
        response.setReturnDate(rental.getReturnDate());
        response.setStatus(rental.getReturnDate() == null ? "RENTED" : "RETURNED");
        return response;
    }
}
