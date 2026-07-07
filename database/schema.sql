-- =========================================================================
-- Sakila Rental System - Adapted PostgreSQL Schema
--
-- This is a reduced, adapted subset of the Sakila sample database,
-- containing only the tables required by this application's scope:
-- role, users, category, film, film_category, inventory, rental.
--
-- "role" and "users" are new tables (not part of the original Sakila
-- schema) added to support authentication and role-based authorization.
-- "users" (not "user") is used because USER is a reserved word in
-- PostgreSQL.
--
-- Run this script once against an empty "sakila" database before
-- starting the application (spring.jpa.hibernate.ddl-auto=validate means
-- Hibernate will only VALIDATE that these tables exist - it will never
-- create, alter or drop anything).
--
-- Usage (psql):
--   psql -U postgres -d sakila -f database/schema.sql
-- Usage (pgAdmin): open this file in the Query Tool of the "sakila"
--   database and execute it.
-- =========================================================================

CREATE TABLE IF NOT EXISTS role (
    role_id     SERIAL PRIMARY KEY,
    name        VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS users (
    user_id     SERIAL PRIMARY KEY,
    username    VARCHAR(50) NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    active      BOOLEAN NOT NULL DEFAULT TRUE,
    role_id     INTEGER NOT NULL REFERENCES role(role_id) ON DELETE RESTRICT,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS category (
    category_id SERIAL PRIMARY KEY,
    name        VARCHAR(25) NOT NULL UNIQUE,
    last_update TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS film (
    film_id         SERIAL PRIMARY KEY,
    title           VARCHAR(255) NOT NULL,
    description     TEXT,
    release_year    INTEGER,
    rental_duration INTEGER NOT NULL DEFAULT 3,
    rental_rate     NUMERIC(4,2) NOT NULL DEFAULT 4.99,
    last_update     TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Join table between film and category. This application enforces
-- exactly one category per film at the service layer (FilmService),
-- while keeping the underlying table structure faithful to the real
-- Sakila film_category relationship table.
CREATE TABLE IF NOT EXISTS film_category (
    film_id     INTEGER NOT NULL REFERENCES film(film_id) ON DELETE CASCADE,
    category_id INTEGER NOT NULL REFERENCES category(category_id) ON DELETE RESTRICT,
    last_update TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (film_id, category_id)
);

-- Each row = one physical copy of a film. ON DELETE RESTRICT on film_id
-- means PostgreSQL itself will refuse to delete a film that still has
-- inventory rows, backing up the application-level check in FilmService.
CREATE TABLE IF NOT EXISTS inventory (
    inventory_id SERIAL PRIMARY KEY,
    film_id      INTEGER NOT NULL REFERENCES film(film_id) ON DELETE RESTRICT,
    last_update  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS rental (
    rental_id    SERIAL PRIMARY KEY,
    rental_date  TIMESTAMP NOT NULL,
    inventory_id INTEGER NOT NULL REFERENCES inventory(inventory_id) ON DELETE RESTRICT,
    user_id      INTEGER NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
    return_date  TIMESTAMP,
    last_update  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Helpful lookup indexes
CREATE INDEX IF NOT EXISTS idx_inventory_film_id ON inventory(film_id);
CREATE INDEX IF NOT EXISTS idx_rental_inventory_id ON rental(inventory_id);
CREATE INDEX IF NOT EXISTS idx_rental_user_id ON rental(user_id);
CREATE INDEX IF NOT EXISTS idx_film_title ON film(LOWER(title));

-- =========================================================================
-- CONCURRENCY SAFEGUARD (database-level)
--
-- A partial unique index that makes it physically impossible for the
-- same inventory item to have two simultaneously ACTIVE rentals
-- (return_date IS NULL). Because the index only covers rows where
-- return_date IS NULL, an inventory item CAN be rented again and again
-- over time (many returned rows are fine) - it just can never have more
-- than one *open* rental at once.
--
-- This is a hard guarantee enforced by PostgreSQL itself, independent of
-- (and in addition to) the application-level PESSIMISTIC_WRITE locking
-- performed in InventoryRepository.findAvailableInventoryForUpdate().
-- Even if the application-level lock were ever bypassed by a bug, this
-- index would still reject the second concurrent INSERT with a unique
-- violation, which GlobalExceptionHandler translates into a controlled
-- HTTP 409 response.
-- =========================================================================
CREATE UNIQUE INDEX IF NOT EXISTS ux_rental_one_active_per_inventory
    ON rental (inventory_id)
    WHERE return_date IS NULL;

-- =========================================================================
-- SEED DATA: roles + one administrator account
--
-- Public self-registration (POST /api/auth/register) always creates USER
-- accounts, so an ADMIN account must be provisioned here instead.
--
-- Username: admin
-- Password: Admin#12345   (use this to log in via Swagger, then change it)
-- The value below is the real BCrypt hash of that password (generated
-- with Python's bcrypt library, rounds=10 - fully compatible with Spring
-- Security's BCryptPasswordEncoder, which reads $2a$/$2b$/$2y$ hashes
-- interchangeably).
-- =========================================================================
INSERT INTO role (name) VALUES ('ADMIN') ON CONFLICT (name) DO NOTHING;
INSERT INTO role (name) VALUES ('USER')  ON CONFLICT (name) DO NOTHING;

INSERT INTO users (username, password, active, role_id)
SELECT 'admin', '$2b$10$Df33PT9ccFo8g4MuccLw0uW4vocvoS/IfhA.FffKt.nuvRQvVOtdi', TRUE, role_id
FROM role WHERE name = 'ADMIN'
ON CONFLICT (username) DO NOTHING;

SELECT 'lima', '$2b$10$Df33PT9ccFo8g4MuccLw0uW4vocvoS/IfhA.FffKt.nuvRQvVOtdi', TRUE, role_id
FROM role WHERE name = 'ADMIN'
ON CONFLICT (username) DO NOTHING;