package com.sakila.rental.service;

import com.sakila.rental.dto.request.RentalItemRequest;
import com.sakila.rental.dto.request.RentalRequest;
import com.sakila.rental.dto.response.AdminRentalResponse;
import com.sakila.rental.dto.response.RentalResponse;
import com.sakila.rental.entity.Inventory;
import com.sakila.rental.entity.Rental;
import com.sakila.rental.entity.User;
import com.sakila.rental.exception.InsufficientStockException;
import com.sakila.rental.exception.InvalidRentalRequestException;
import com.sakila.rental.exception.RentalAlreadyReturnedException;
import com.sakila.rental.exception.RentalOwnershipException;
import com.sakila.rental.exception.ResourceNotFoundException;
import com.sakila.rental.mapper.RentalMapper;
import com.sakila.rental.repository.FilmRepository;
import com.sakila.rental.repository.InventoryRepository;
import com.sakila.rental.repository.RentalRepository;
import com.sakila.rental.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final UserRepository userRepository;
    private final FilmRepository filmRepository;
    private final InventoryRepository inventoryRepository;
    private final RentalRepository rentalRepository;
    private final RentalMapper rentalMapper;

    /**
     * Rents one or several films in a single request ("rental cart").
     *
     * Phase 1 - VALIDATE THE COMPLETE REQUEST, creating nothing yet:
     *   for every requested item, check the film exists, the quantity is
     *   valid, and enough inventory is available (locking the candidate
     *   rows with PESSIMISTIC_WRITE and excluding any row already claimed
     *   earlier in this same request, so the same inventory item can never
     *   be selected twice within one call). If ANY item fails validation,
     *   an exception is thrown immediately and - because nothing has been
     *   persisted yet - there is nothing to roll back.
     *
     * Phase 2 - EXECUTE: only after every item has passed validation are
     *   the Rental rows actually created.
     *
     * The whole method is @Transactional, so even if something unexpected
     * fails during phase 2, every change made so far in this method is
     * rolled back atomically - the database is guaranteed to never contain
     * a partial rental.
     */
    @Transactional
    public List<RentalResponse> rentFilms(RentalRequest request, Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new InvalidRentalRequestException("User account is not active");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new InvalidRentalRequestException("The rental request must contain at least one item");
        }

        Set<Integer> claimedInventoryIds = new HashSet<>();
        List<Inventory> plan = new ArrayList<>(); // flattened, in request order

        for (RentalItemRequest item : request.getItems()) {
            if (item.getFilmId() == null) {
                throw new InvalidRentalRequestException("filmId is required for every rental item");
            }
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new InvalidRentalRequestException(
                        "Quantity for film " + item.getFilmId() + " must be greater than zero");
            }
            if (!filmRepository.existsById(item.getFilmId())) {
                throw new ResourceNotFoundException("Film " + item.getFilmId() + " not found");
            }

            List<Inventory> available = inventoryRepository.findAvailableInventoryForUpdate(item.getFilmId());
            available.removeIf(inv -> claimedInventoryIds.contains(inv.getInventoryId()));

            if (available.size() < item.getQuantity()) {
                throw new InsufficientStockException(
                        "Film " + item.getFilmId() + " has only " + available.size() + " available inventory item(s)");
            }

            List<Inventory> chosen = available.subList(0, item.getQuantity());
            for (Inventory inv : chosen) {
                claimedInventoryIds.add(inv.getInventoryId());
                plan.add(inv);
            }
        }

        LocalDateTime now = LocalDateTime.now();
        List<Rental> createdRentals = new ArrayList<>();
        for (Inventory inv : plan) {
            Rental rental = new Rental();
            rental.setInventory(inv);
            rental.setUser(user);
            rental.setRentalDate(now);
            rental.setReturnDate(null);
            rental.setLastUpdate(now);
            createdRentals.add(rentalRepository.save(rental));
        }

        return createdRentals.stream()
                .map(r -> rentalMapper.toResponse(r, r.getInventory().getFilm().getTitle()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> getMyActiveRentals(Integer userId) {
        return rentalRepository.findActiveRentalsByUser(userId).stream()
                .map(r -> rentalMapper.toResponse(r, r.getInventory().getFilm().getTitle()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> getMyHistory(Integer userId) {
        return rentalRepository.findHistoryByUser(userId).stream()
                .map(r -> rentalMapper.toResponse(r, r.getInventory().getFilm().getTitle()))
                .collect(Collectors.toList());
    }

    /**
     * Locks the rental row (PESSIMISTIC_WRITE) before checking/updating it,
     * so two concurrent "return" calls for the same rental can never both
     * succeed: the second one blocks, then re-reads the now-committed
     * return_date and correctly receives RentalAlreadyReturnedException.
     * Availability increases implicitly - there is no counter to flip,
     * because availability is always derived from the absence of an
     * active rental row for that inventory item.
     */
    @Transactional
    public RentalResponse returnFilm(Integer rentalId, Integer userId) {
        Rental rental = rentalRepository.findByIdForUpdate(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental with id " + rentalId + " not found"));

        if (!rental.getUser().getUserId().equals(userId)) {
            throw new RentalOwnershipException("This rental does not belong to the authenticated user");
        }
        if (rental.getReturnDate() != null) {
            throw new RentalAlreadyReturnedException("Rental " + rentalId + " has already been returned");
        }

        LocalDateTime now = LocalDateTime.now();
        rental.setReturnDate(now);
        rental.setLastUpdate(now);
        Rental saved = rentalRepository.save(rental);

        return rentalMapper.toResponse(saved, saved.getInventory().getFilm().getTitle());
    }

    // ---- Administrative queries ---------------------------------------------

    @Transactional(readOnly = true)
    public List<AdminRentalResponse> getAllRentalsForAdmin() {
        return rentalRepository.findAllWithDetails().stream()
                .map(rentalMapper::toAdminResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdminRentalResponse> getActiveRentalsForAdmin() {
        return rentalRepository.findActiveWithDetails().stream()
                .map(rentalMapper::toAdminResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdminRentalResponse> getReturnedRentalsForAdmin() {
        return rentalRepository.findReturnedWithDetails().stream()
                .map(rentalMapper::toAdminResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdminRentalResponse> getRentalsByUserForAdmin(Integer userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User with id " + userId + " not found");
        }
        return rentalRepository.findByUserWithDetails(userId).stream()
                .map(rentalMapper::toAdminResponse)
                .collect(Collectors.toList());
    }
}
