package com.sakila.rental.service;

import com.sakila.rental.dto.request.InventoryRequest;
import com.sakila.rental.dto.response.InventoryResponse;
import com.sakila.rental.entity.Film;
import com.sakila.rental.entity.Inventory;
import com.sakila.rental.exception.ResourceNotFoundException;
import com.sakila.rental.repository.FilmRepository;
import com.sakila.rental.repository.InventoryRepository;
import com.sakila.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final FilmRepository filmRepository;
    private final InventoryRepository inventoryRepository;
    private final RentalRepository rentalRepository;

    /**
     * Creates `quantity` independent inventory rows for a film in a single
     * transaction. If quantity is 3, exactly 3 new rows are inserted - one
     * per physical copy - never a single row with a "count" column.
     */
    @Transactional
    public InventoryResponse addInventory(InventoryRequest request) {
        Film film = filmRepository.findById(request.getFilmId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Film with id " + request.getFilmId() + " not found"));

        LocalDateTime now = LocalDateTime.now();
        List<Integer> createdIds = new ArrayList<>();

        for (int i = 0; i < request.getQuantity(); i++) {
            Inventory inventory = new Inventory();
            inventory.setFilm(film);
            inventory.setLastUpdate(now);
            inventory = inventoryRepository.save(inventory);
            createdIds.add(inventory.getInventoryId());
        }

        long total = inventoryRepository.countByFilmFilmId(film.getFilmId());
        long rented = rentalRepository.countActiveByFilmId(film.getFilmId());

        return new InventoryResponse(film.getFilmId(), film.getTitle(), createdIds, total, rented, total - rented);
    }
}
