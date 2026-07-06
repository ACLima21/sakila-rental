package com.sakila.rental.controller;

import com.sakila.rental.dto.request.RentalRequest;
import com.sakila.rental.dto.response.RentalResponse;
import com.sakila.rental.security.UserPrincipal;
import com.sakila.rental.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
@Tag(name = "Rentals", description = "Rent, consult and return movies (USER role)")
@SecurityRequirement(name = "bearerAuth")
public class RentalController {

    private final RentalService rentalService;

    @PostMapping
    @Operation(summary = "Rent one or several films in a single request (a rental cart)")
    public ResponseEntity<List<RentalResponse>> rent(@Valid @RequestBody RentalRequest request,
                                                       @AuthenticationPrincipal UserPrincipal principal) {
        List<RentalResponse> response = rentalService.rentFilms(request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my-active-rentals")
    @Operation(summary = "List the authenticated user's currently active (not yet returned) rentals")
    public ResponseEntity<List<RentalResponse>> myActiveRentals(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(rentalService.getMyActiveRentals(principal.getUserId()));
    }

    @GetMapping("/my-history")
    @Operation(summary = "List the authenticated user's complete rental history (active and returned)")
    public ResponseEntity<List<RentalResponse>> myHistory(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(rentalService.getMyHistory(principal.getUserId()));
    }

    @PutMapping("/{rentalId}/return")
    @Operation(summary = "Return a previously rented film")
    public ResponseEntity<RentalResponse> returnFilm(@PathVariable Integer rentalId,
                                                       @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(rentalService.returnFilm(rentalId, principal.getUserId()));
    }
}
