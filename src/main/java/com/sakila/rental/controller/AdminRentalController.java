package com.sakila.rental.controller;

import com.sakila.rental.dto.response.AdminRentalResponse;
import com.sakila.rental.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/rentals")
@RequiredArgsConstructor
@Tag(name = "Admin - Rentals", description = "Administrative rental queries (ADMIN only)")
@SecurityRequirement(name = "bearerAuth")
public class AdminRentalController {

    private final RentalService rentalService;

    @GetMapping
    @Operation(summary = "List every rental performed by every user")
    public ResponseEntity<List<AdminRentalResponse>> getAll() {
        return ResponseEntity.ok(rentalService.getAllRentalsForAdmin());
    }

    @GetMapping("/active")
    @Operation(summary = "List every currently active rental (return_date IS NULL) across all users")
    public ResponseEntity<List<AdminRentalResponse>> getActive() {
        return ResponseEntity.ok(rentalService.getActiveRentalsForAdmin());
    }

    @GetMapping("/returned")
    @Operation(summary = "List every returned rental across all users")
    public ResponseEntity<List<AdminRentalResponse>> getReturned() {
        return ResponseEntity.ok(rentalService.getReturnedRentalsForAdmin());
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "List all rentals (active and returned) made by a specific user")
    public ResponseEntity<List<AdminRentalResponse>> getByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(rentalService.getRentalsByUserForAdmin(userId));
    }
}
