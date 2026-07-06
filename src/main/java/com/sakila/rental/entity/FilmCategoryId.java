package com.sakila.rental.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Composite primary key for the film_category join table
 * (film_id, category_id), mirroring Sakila's real schema.
 */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FilmCategoryId implements Serializable {

    private Integer filmId;
    private Integer categoryId;
}
