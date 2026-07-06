package com.sakila.rental.mapper;

import com.sakila.rental.dto.response.FilmResponse;
import com.sakila.rental.entity.Film;
import org.springframework.stereotype.Component;

@Component
public class FilmMapper {

    /**
     * @param total     total number of inventory rows for this film
     * @param rented    number of those rows currently attached to an active rental
     * @param available total - rented (never stored, always computed by the caller)
     */
    public FilmResponse toResponse(Film film, String categoryName, long total, long rented, long available) {
        FilmResponse response = new FilmResponse();
        response.setFilmId(film.getFilmId());
        response.setTitle(film.getTitle());
        response.setDescription(film.getDescription());
        response.setReleaseYear(film.getReleaseYear());
        response.setRentalDuration(film.getRentalDuration());
        response.setCategory(categoryName);
        response.setRentalRate(film.getRentalRate());
        response.setTotalStock(total);
        response.setRentedStock(rented);
        response.setAvailableStock(available);
        return response;
    }
}
