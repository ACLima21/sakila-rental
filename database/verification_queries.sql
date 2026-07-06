-- =========================================================================
-- Sakila Rental System - PostgreSQL Verification Queries
--
-- These 6 queries verify, directly against PostgreSQL, the operations
-- performed through Swagger during the required workflow evidence walk-
-- through. Replace the placeholder values (film titles, usernames,
-- :filmId) with the actual data you created during your own test run
-- before taking the screenshots for the technical report.
-- =========================================================================


-- =========================================================================
-- Query 1. Verify a newly created category
-- Purpose: confirms that the category submitted through
--          POST /api/admin/categories was correctly persisted.
-- Relationship with Swagger: run right after creating a category
--          (e.g. "Science Fiction") through the admin endpoint.
-- =========================================================================
SELECT category_id, name, last_update
FROM category
WHERE name = 'Science Fiction';


-- =========================================================================
-- Query 2. Film with its associated category
-- Purpose: confirms that POST /api/admin/films correctly created the
--          film AND the film_category relationship row, in the same
--          transaction.
-- Relationship with Swagger: run right after registering a film (e.g.
--          "Interstellar") associated with the category from Query 1.
-- =========================================================================
SELECT f.film_id, f.title, f.rental_rate, c.name AS category
FROM film f
JOIN film_category fc ON fc.film_id = f.film_id
JOIN category c ON c.category_id = fc.category_id
WHERE f.title = 'Interstellar';


-- =========================================================================
-- Query 3. Inventory records created for a film
-- Purpose: confirms that "initialStock" independent inventory rows were
--          created for the film - one row per physical copy, never a
--          single row with a counter.
-- Relationship with Swagger: run right after registering the film with
--          e.g. initialStock = 4; expect exactly 4 rows.
-- =========================================================================
SELECT inventory_id, film_id, last_update
FROM inventory
WHERE film_id = :filmId
ORDER BY inventory_id;


-- =========================================================================
-- Query 4. Active rentals for a specific user
-- Purpose: confirms that GET /api/rentals/my-active-rentals only returns
--          rentals belonging to the authenticated user with
--          return_date IS NULL.
-- Relationship with Swagger: run after a regular user rents one or more
--          films and calls GET /api/rentals/my-active-rentals.
-- =========================================================================
SELECT r.rental_id, u.username, f.title, r.inventory_id, r.rental_date
FROM rental r
JOIN users u ON u.user_id = r.user_id
JOIN inventory i ON i.inventory_id = r.inventory_id
JOIN film f ON f.film_id = i.film_id
WHERE u.username = 'user1'
  AND r.return_date IS NULL;


-- =========================================================================
-- Query 5. Returned rentals and their return dates
-- Purpose: confirms that PUT /api/rentals/{id}/return correctly set
--          return_date, and that the row remains in the table
--          afterwards (rental history is never deleted).
-- Relationship with Swagger: run after returning a film through the
--          "return" endpoint.
-- =========================================================================
SELECT r.rental_id, f.title, r.rental_date, r.return_date
FROM rental r
JOIN inventory i ON i.inventory_id = r.inventory_id
JOIN film f ON f.film_id = i.film_id
WHERE r.return_date IS NOT NULL
ORDER BY r.return_date DESC;


-- =========================================================================
-- Query 6. Available inventory for a specific film (most complex query)
-- Purpose: recomputes, directly in PostgreSQL, the same "availableStock"
--          value that GET /api/films/{id}/availability returns from the
--          API - proving the availability logic is genuinely derived
--          from the inventory/rental relationship, and not from a
--          manually edited numeric field.
-- Relationship with Swagger: compare the row COUNT returned by this
--          query with the "availableStock" field returned by
--          GET /api/films/{filmId}/availability for the same film.
-- =========================================================================
SELECT i.inventory_id, i.film_id
FROM inventory i
WHERE i.film_id = :filmId
AND NOT EXISTS (
    SELECT 1
    FROM rental r
    WHERE r.inventory_id = i.inventory_id
      AND r.return_date IS NULL
);
