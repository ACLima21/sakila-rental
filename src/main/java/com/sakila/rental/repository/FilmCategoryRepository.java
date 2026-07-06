package com.sakila.rental.repository;

import com.sakila.rental.entity.FilmCategory;
import com.sakila.rental.entity.FilmCategoryId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FilmCategoryRepository extends JpaRepository<FilmCategory, FilmCategoryId> {

    Optional<FilmCategory> findByFilmFilmId(Integer filmId);

    long countByCategoryCategoryId(Integer categoryId);

    void deleteByFilmFilmId(Integer filmId);
}
