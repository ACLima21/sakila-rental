package com.sakila.rental.service;

import com.sakila.rental.dto.request.FilmCreateRequest;
import com.sakila.rental.dto.request.FilmUpdateRequest;
import com.sakila.rental.dto.response.FilmResponse;
import com.sakila.rental.entity.Category;
import com.sakila.rental.entity.Film;
import com.sakila.rental.entity.FilmCategory;
import com.sakila.rental.entity.Inventory;
import com.sakila.rental.exception.ResourceInUseException;
import com.sakila.rental.exception.ResourceNotFoundException;
import com.sakila.rental.mapper.FilmMapper;
import com.sakila.rental.repository.CategoryRepository;
import com.sakila.rental.repository.FilmCategoryRepository;
import com.sakila.rental.repository.FilmRepository;
import com.sakila.rental.repository.InventoryRepository;
import com.sakila.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FilmService {

    private final FilmRepository filmRepository;
    private final CategoryRepository categoryRepository;
    private final FilmCategoryRepository filmCategoryRepository;
    private final InventoryRepository inventoryRepository;
    private final RentalRepository rentalRepository;
    private final FilmMapper filmMapper;

    /**
     * Registers a film, links it to its category, and creates its initial
     * inventory copies as ONE atomic unit. If any step fails (e.g. the
     * category disappears mid-request, or a constraint is violated while
     * creating an inventory row), @Transactional rolls back everything -
     * the film, the film_category link and any inventory rows already
     * flushed in this method - leaving the database exactly as it was
     * before the call.
     */
    @Transactional
    public FilmResponse createFilm(FilmCreateRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category with id " + request.getCategoryId() + " not found"));

        LocalDateTime now = LocalDateTime.now();

        Film film = new Film();
        film.setTitle(request.getTitle());
        film.setDescription(request.getDescription());
        film.setReleaseYear(request.getReleaseYear());
        film.setRentalDuration(request.getRentalDuration());
        film.setRentalRate(request.getRentalRate());
        film.setLastUpdate(now);
        film = filmRepository.save(film);

        FilmCategory filmCategory = new FilmCategory();
        filmCategory.setFilm(film);
        filmCategory.setCategory(category);
        filmCategory.setLastUpdate(now);
        filmCategoryRepository.save(filmCategory);

        int stock = request.getInitialStock() == null ? 0 : request.getInitialStock();
        for (int i = 0; i < stock; i++) {
            Inventory inventory = new Inventory();
            inventory.setFilm(film);
            inventory.setLastUpdate(now);
            inventoryRepository.save(inventory);
        }

        return filmMapper.toResponse(film, category.getName(), stock, 0L, stock);
    }

    @Transactional(readOnly = true)
    public List<FilmResponse> search(String title, Integer categoryId) {
        String normalizedTitle = (title == null || title.isBlank()) ? null : title;
        return filmRepository.search(normalizedTitle, categoryId).stream()
                .map(this::toResponseWithComputedStock)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FilmResponse getAvailability(Integer filmId) {
        Film film = filmRepository.findById(filmId)
                .orElseThrow(() -> new ResourceNotFoundException("Film with id " + filmId + " not found"));
        return toResponseWithComputedStock(film);
    }

    /**
     * Applies a partial update. If categoryId is supplied, the new category
     * must exist (validated before anything is changed), and the
     * film_category relationship row is updated to point at it - all
     * within the same transaction as the rest of the film update.
     */
    @Transactional
    public FilmResponse updateFilm(Integer filmId, FilmUpdateRequest request) {
        Film film = filmRepository.findById(filmId)
                .orElseThrow(() -> new ResourceNotFoundException("Film with id " + filmId + " not found"));

        if (request.getTitle() != null) film.setTitle(request.getTitle());
        if (request.getDescription() != null) film.setDescription(request.getDescription());
        if (request.getReleaseYear() != null) film.setReleaseYear(request.getReleaseYear());
        if (request.getRentalDuration() != null) film.setRentalDuration(request.getRentalDuration());
        if (request.getRentalRate() != null) film.setRentalRate(request.getRentalRate());
        film.setLastUpdate(LocalDateTime.now());

        Category resultingCategory;
        if (request.getCategoryId() != null) {
            Category newCategory = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category with id " + request.getCategoryId() + " not found"));

            FilmCategory existingLink = filmCategoryRepository.findByFilmFilmId(filmId).orElse(null);
            boolean alreadyLinked = existingLink != null
                    && existingLink.getCategory().getCategoryId().equals(newCategory.getCategoryId());

            if (!alreadyLinked) {
                if (existingLink != null) {
                    filmCategoryRepository.delete(existingLink);
                    filmCategoryRepository.flush();
                }
                FilmCategory newLink = new FilmCategory();
                newLink.setFilm(film);
                newLink.setCategory(newCategory);
                newLink.setLastUpdate(LocalDateTime.now());
                filmCategoryRepository.save(newLink);
            }
            resultingCategory = newCategory;
        } else {
            resultingCategory = filmCategoryRepository.findByFilmFilmId(filmId)
                    .map(FilmCategory::getCategory)
                    .orElse(null);
        }

        filmRepository.save(film);
        return toResponseWithComputedStock(film, resultingCategory);
    }

    /**
     * Refuses deletion (with a controlled 409 message) when the film still
     * has inventory rows, since deleting it would leave orphaned inventory
     * or violate the foreign key. Backed at the database level by
     * inventory.film_id having ON DELETE RESTRICT as a safety net.
     */
    @Transactional
    public void deleteFilm(Integer filmId) {
        Film film = filmRepository.findById(filmId)
                .orElseThrow(() -> new ResourceNotFoundException("Film with id " + filmId + " not found"));

        long inventoryCount = inventoryRepository.countByFilmFilmId(filmId);
        if (inventoryCount > 0) {
            throw new ResourceInUseException(
                    "Cannot delete film '" + film.getTitle() + "' because it has " + inventoryCount
                            + " inventory item(s) associated. Remove the inventory first.");
        }

        filmCategoryRepository.deleteByFilmFilmId(filmId);
        filmRepository.delete(film);
    }

    private FilmResponse toResponseWithComputedStock(Film film) {
        String categoryName = filmCategoryRepository.findByFilmFilmId(film.getFilmId())
                .map(fc -> fc.getCategory().getName())
                .orElse(null);
        return toResponseWithComputedStock(film, categoryName);
    }

    private FilmResponse toResponseWithComputedStock(Film film, Category category) {
        return toResponseWithComputedStock(film, category != null ? category.getName() : null);
    }

    private FilmResponse toResponseWithComputedStock(Film film, String categoryName) {
        long total = inventoryRepository.countByFilmFilmId(film.getFilmId());
        long rented = rentalRepository.countActiveByFilmId(film.getFilmId());
        return filmMapper.toResponse(film, categoryName, total, rented, total - rented);
    }
}
