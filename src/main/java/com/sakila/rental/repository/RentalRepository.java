package com.sakila.rental.repository;

import com.sakila.rental.entity.Rental;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Integer> {

    @Query("SELECT COUNT(r) FROM Rental r WHERE r.inventory.film.filmId = :filmId AND r.returnDate IS NULL")
    long countActiveByFilmId(@Param("filmId") Integer filmId);

    /**
     * Locks a single rental row for the duration of the return transaction,
     * preventing two concurrent "return" requests for the same rental from
     * both succeeding (the second one blocks, then re-reads the already
     * updated return_date and correctly receives RentalAlreadyReturnedException).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Rental r WHERE r.rentalId = :id")
    Optional<Rental> findByIdForUpdate(@Param("id") Integer id);

    @Query("SELECT r FROM Rental r JOIN FETCH r.inventory i JOIN FETCH i.film " +
           "WHERE r.user.userId = :userId AND r.returnDate IS NULL ORDER BY r.rentalDate DESC")
    List<Rental> findActiveRentalsByUser(@Param("userId") Integer userId);

    @Query("SELECT r FROM Rental r JOIN FETCH r.inventory i JOIN FETCH i.film " +
           "WHERE r.user.userId = :userId ORDER BY r.rentalDate DESC")
    List<Rental> findHistoryByUser(@Param("userId") Integer userId);

    @Query("SELECT r FROM Rental r JOIN FETCH r.inventory i JOIN FETCH i.film JOIN FETCH r.user " +
           "ORDER BY r.rentalDate DESC")
    List<Rental> findAllWithDetails();

    @Query("SELECT r FROM Rental r JOIN FETCH r.inventory i JOIN FETCH i.film JOIN FETCH r.user " +
           "WHERE r.returnDate IS NULL ORDER BY r.rentalDate DESC")
    List<Rental> findActiveWithDetails();

    @Query("SELECT r FROM Rental r JOIN FETCH r.inventory i JOIN FETCH i.film JOIN FETCH r.user " +
           "WHERE r.returnDate IS NOT NULL ORDER BY r.rentalDate DESC")
    List<Rental> findReturnedWithDetails();

    @Query("SELECT r FROM Rental r JOIN FETCH r.inventory i JOIN FETCH i.film JOIN FETCH r.user " +
           "WHERE r.user.userId = :userId ORDER BY r.rentalDate DESC")
    List<Rental> findByUserWithDetails(@Param("userId") Integer userId);
}
