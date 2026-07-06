package com.sakila.rental.repository;

import com.sakila.rental.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.QueryHint;

import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Integer> {

    long countByFilmFilmId(Integer filmId);

    boolean existsByFilmFilmId(Integer filmId);

    /**
     * Returns the inventory rows of a film that currently have no active
     * rental (return_date IS NULL), locking each returned row with
     * PostgreSQL's SELECT ... FOR UPDATE (PESSIMISTIC_WRITE).
     *
     * This is the core of the concurrency control strategy: if two users
     * try to rent the last available copy of the same film at the same
     * time, the second transaction blocks on this query until the first
     * transaction commits or rolls back. When it resumes, PostgreSQL
     * re-evaluates the NOT EXISTS condition against the now-committed
     * data, so the row that was just rented by the first transaction is
     * correctly excluded from the second transaction's result set.
     *
     * A 5 second lock timeout prevents an indefinite wait; if it is
     * exceeded a LockTimeoutException/PessimisticLockingFailureException
     * is thrown and translated into a controlled 409 response by
     * GlobalExceptionHandler.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000")})
    @Query("SELECT i FROM Inventory i JOIN FETCH i.film WHERE i.film.filmId = :filmId AND i.inventoryId NOT IN " +
           "(SELECT r.inventory.inventoryId FROM Rental r WHERE r.returnDate IS NULL)")
    List<Inventory> findAvailableInventoryForUpdate(@Param("filmId") Integer filmId);
}
