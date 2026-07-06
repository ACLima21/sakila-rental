package com.sakila.rental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Join entity representing the Sakila "film_category" relationship
 * table. This application enforces exactly one category per film at
 * the service layer (FilmService), even though the underlying table
 * structure supports a full many-to-many relationship as in the
 * original Sakila schema.
 *
 * @MapsId means the id (film_id, category_id) is automatically derived
 * from the associated Film and Category entities - it never needs to
 * be set manually.
 */
@Entity
@Table(name = "film_category")
@Getter
@Setter
@NoArgsConstructor
public class FilmCategory {

    @EmbeddedId
    private FilmCategoryId id = new FilmCategoryId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("filmId")
    @JoinColumn(name = "film_id")
    private Film film;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("categoryId")
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "last_update", nullable = false)
    private LocalDateTime lastUpdate;
}
