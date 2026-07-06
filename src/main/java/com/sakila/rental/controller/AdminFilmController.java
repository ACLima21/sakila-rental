package com.sakila.rental.controller;

import com.sakila.rental.dto.request.FilmCreateRequest;
import com.sakila.rental.dto.request.FilmUpdateRequest;
import com.sakila.rental.dto.response.FilmResponse;
import com.sakila.rental.service.FilmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/films")
@RequiredArgsConstructor
@Tag(name = "Admin - Films", description = "Administrative film management (ADMIN only)")
@SecurityRequirement(name = "bearerAuth")
public class AdminFilmController {

    private final FilmService filmService;

    @PostMapping
    @Operation(summary = "Register a film, link it to a category, and create its initial inventory copies")
    public ResponseEntity<FilmResponse> create(@Valid @RequestBody FilmCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(filmService.createFilm(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a film (title, description, year, duration, rate, and/or category)")
    public ResponseEntity<FilmResponse> update(@PathVariable Integer id, @Valid @RequestBody FilmUpdateRequest request) {
        return ResponseEntity.ok(filmService.updateFilm(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a film (rejected if inventory still exists for it)")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        filmService.deleteFilm(id);
        return ResponseEntity.noContent().build();
    }
}
