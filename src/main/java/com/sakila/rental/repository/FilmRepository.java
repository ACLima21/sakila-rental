package com.sakila.rental.repository;

import com.sakila.rental.entity.Film;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FilmRepository extends JpaRepository<Film, Integer> {

    /**
     * Search films by optional title fragment (case-insensitive) and/or
     * category id. Either parameter may be null, in which case that
     * condition is simply not applied.
     */
    @Query("SELECT f FROM Film f WHERE " +
           "(:title IS NULL OR LOWER(f.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:categoryId IS NULL OR EXISTS (SELECT fc FROM FilmCategory fc WHERE fc.film = f AND fc.category.categoryId = :categoryId)) " +
           "ORDER BY f.title")
    List<Film> search(@Param("title") String title, @Param("categoryId") Integer categoryId);
}
