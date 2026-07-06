package com.sakila.rental.controller;

import com.sakila.rental.dto.response.FilmResponse;
import com.sakila.rental.service.FilmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/films")
@RequiredArgsConstructor
@Tag(name = "Films", description = "Browse and search movies (any authenticated user)")
@SecurityRequirement(name = "bearerAuth")
public class FilmController {

    private final FilmService filmService;

    @GetMapping
    @Operation(summary = "Search films by optional title fragment and/or category id")
    public ResponseEntity<List<FilmResponse>> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer categoryId) {
        return ResponseEntity.ok(filmService.search(title, categoryId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a film by id, including current availability")
    public ResponseEntity<FilmResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(filmService.getAvailability(id));
    }

    @GetMapping("/{id}/availability")
    @Operation(summary = "Get current stock availability for a film")
    public ResponseEntity<FilmResponse> getAvailability(@PathVariable Integer id) {
        return ResponseEntity.ok(filmService.getAvailability(id));
    }
}
