# Sakila Movie Rental API

Spring Boot 3.5.16 (Java 21) REST API for a movie rental system, backed by
PostgreSQL (Sakila database, adapted), with Spring Data JPA, Spring
Security + JWT, BCrypt password hashing, role-based authorization,
transaction management, pessimistic-locking concurrency control, and
Swagger/OpenAPI documentation. Packaged as a WAR.

> **This README is operational documentation only** - it explains how to
> configure, run and test the project. It is **not** the academic
> technical report required by the assignment. You write that separately,
> using the screenshots and query results you capture while following the
> workflow below as your evidence.

---

## 1. Prerequisites (Windows)

| Tool | Required version | Why |
|---|---|---|
| Java | **21** (LTS) | Spring Boot 3.5.x requires Java 17+; this project targets 21 |
| Maven | 3.9+ | Builds the project and the WAR file |
| PostgreSQL | 14+ | Database (you said you already have this installed) |
| VS Code | latest | Your IDE |

### 1.1 Install Java 21

Your current Java 15 will **not** work with Spring Boot 3.x - the
minimum is Java 17. Easiest path on Windows:

1. Go to <https://adoptium.net> and download the **Eclipse Temurin 21
   (LTS) — Windows x64 .msi** installer.
2. Run it. On the "Custom Setup" screen, make sure **"Set JAVA_HOME
   variable"** and **"Add to PATH"** are both enabled (they usually are
   by default).
3. Open a **new** PowerShell/Command Prompt window (important - old
   windows won't see the change) and confirm:
   ```powershell
   java -version
   ```
   You should see `openjdk version "21..."`.

Alternative (if you have `winget`):
```powershell winget install EclipseAdoptium.Temurin.21.JDK
```

### 1.2 Install Maven

```powershell
winget install Apache.Maven
```
Then open a new terminal and confirm:
```powershell
mvn -version
```
It should report both Maven's version and Java 21.

(If `winget` isn't available: download the binary zip from
<https://maven.apache.org/download.cgi>, extract it e.g. to
`C:\Program Files\Apache\maven`, and add `C:\Program Files\Apache\maven\bin`
to your PATH via System Environment Variables.)

### 1.3 VS Code extensions

Install the **"Extension Pack for Java"** (id: `vscjava.vscode-java-pack`)
and the **"Spring Boot Extension Pack"** (id: `vmware.vscode-boot-dev-pack`)
from the Extensions marketplace. These give you Maven integration, a
Run/Debug lens above `main()`, and a Spring Boot Dashboard.

---

## 2. Set up PostgreSQL

You said Postgres is installed but empty - here's the full path.

### 2.1 Create the database and a dedicated application role

Open **pgAdmin** (Query Tool on any database) or `psql` and run:

```sql
CREATE DATABASE sakila;

CREATE USER sakila_app WITH PASSWORD 'ChooseYourOwnStrongPassword123';
GRANT ALL PRIVILEGES ON DATABASE sakila TO sakila_app;
```

Then connect to the **sakila** database specifically (not the default
`postgres` one) and run:
```sql
GRANT ALL ON SCHEMA public TO sakila_app;
```
(Needed on PostgreSQL 15+, harmless on older versions.)

Using a dedicated role instead of the `postgres` superuser matches the
assignment's security expectations and is what `DB_USERNAME` /
`DB_PASSWORD` below should refer to.

### 2.2 Create the schema

Run `database/schema.sql` against the `sakila` database:

- **pgAdmin**: right-click the `sakila` database → Query Tool → open
  `database/schema.sql` → Execute (F5).
- **psql**:
  ```powershell
  psql -U postgres -d sakila -f database\schema.sql
  ```

This creates all 7 tables (`role`, `users`, `category`, `film`,
`film_category`, `inventory`, `rental`), the partial unique index that
prevents double-active-rentals on the same inventory item, and seeds the
`ADMIN`/`USER` roles plus one ready-to-use administrator account:

```
username: admin
password: Admin#12345
```

Change or remove this account before any real deployment - it exists so
you (and the evaluator) can log in as ADMIN immediately without a
chicken-and-egg problem (public registration only ever creates USER
accounts, by design).

---

## 3. Configure environment variables (Windows)

The app reads `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET` from OS
environment variables - never from source code - so credentials never
end up in Git. See `.env.example` for the full list.

**Recommended: set them as persistent Windows User environment
variables**, so every tool (terminal, `mvn`, VS Code's debugger) picks
them up the same way:

1. Press `Win + R`, type `sysdm.cpl`, Enter → **Advanced** tab →
   **Environment Variables**.
2. Under "User variables", click **New** three times to add:
   - `DB_USERNAME` = `sakila_app`
   - `DB_PASSWORD` = the password you chose in step 2.1
   - `JWT_SECRET` = any random string of 32+ characters (e.g. generate one
     with `powershell -c "[guid]::NewGuid().ToString() + [guid]::NewGuid().ToString()"`)
3. Click OK on all dialogs.
4. **Fully close and reopen VS Code** (and any terminals) - environment
   variables are only picked up by processes started after the change.

Quick alternative for a single PowerShell session (does not persist,
and won't be seen by VS Code's own debugger unless VS Code itself was
launched from that same terminal):
```powershell
$env:DB_USERNAME="sakila_app"
$env:DB_PASSWORD="ChooseYourOwnStrongPassword123"
$env:JWT_SECRET="a-random-string-at-least-32-characters-long"
```

---

## 4. Run the project

Open the `sakila-rental` folder in VS Code (File → Open Folder). Give
the Java extension a minute to import the Maven project.

**Run directly (development):**
```powershell
mvn spring-boot:run
```
or use the Run/Debug lens above `SakilaRentalApplication.main()` in VS
Code, or the Spring Boot Dashboard in the sidebar.

**Build the deployable WAR:**
```powershell
mvn clean package
```
The WAR is produced at `target\sakila-rental.war`. Verify it's there:
```powershell
dir target\sakila-rental.war
```
This WAR can be deployed to any external Tomcat instance, or you can
keep using `mvn spring-boot:run` for local testing and grading.

Once running, Swagger UI is at:
```
http://localhost:8080/swagger-ui.html
```

---

## 5. Testing the full workflow through Swagger

Suggested order (matches the assignment's required workflow evidence -
capture a screenshot at each step for your report):

1. Confirm PostgreSQL is running and the app started without errors.
2. Open Swagger UI.
3. `POST /api/auth/login` with `admin` / `Admin#12345` → copy the
   returned `token`.
4. Click **Authorize** (top right of Swagger UI) → enter
   `Bearer <token>` → Authorize.
5. `POST /api/admin/categories` → create a category (e.g.
   `{"name": "Science Fiction"}`).
6. Verify it in PostgreSQL with **Query 1** (`database/verification_queries.sql`).
7. `POST /api/admin/films` → register a film with `initialStock` (e.g. 4)
   and the `categoryId` from step 5.
8. Verify the film + category with **Query 2**, and the 4 inventory rows
   with **Query 3**.
9. `POST /api/auth/register` → create a regular user (e.g. `user1` /
   `Password123`).
10. Log out (Authorize → Logout) and `POST /api/auth/login` as `user1` →
    Authorize again with the new token.
11. `GET /api/films` and `GET /api/films/{id}/availability` to see the
    catalog and current stock.
12. `POST /api/rentals` to rent the film (one item, quantity 1).
13. Re-check availability - it should have dropped by 1 - and verify the
    rental row in PostgreSQL with **Query 4**.
14. `GET /api/rentals/my-active-rentals`.
15. `POST /api/rentals` again with **several** films in one `items` array
    to test the multi-rental cart.
16. Try to rent **more copies than available** to see the controlled 409
    "insufficient stock" response, and confirm in PostgreSQL that no
    partial rental was created.
17. `GET /api/rentals/my-history`.
18. `PUT /api/rentals/{rentalId}/return` to return a film.
19. Verify the return with **Query 5**, and confirm availability is
    restored with **Query 6**.
20. Log back in as `admin` and try `GET /api/admin/rentals`,
    `/active`, `/returned`, `/user/{userId}`.
21. `mvn clean package` → confirm `target\sakila-rental.war` exists.
22. Push the project to GitHub (see below).

---

## 6. Pushing to GitHub

A local Git repository has already been initialized for you with an
initial commit. To publish it:

```powershell
git remote add origin https://github.com/<your-username>/<your-repo>.git
git branch -M main
git push -u origin main
```

`.env`, `target/`, and IDE files are already excluded via `.gitignore` -
your real database password and JWT secret will never be committed.

---

## 7. Design notes (useful when writing your report)

- **Why JWT instead of sessions**: the API is stateless
  (`SessionCreationPolicy.STATELESS`), so it scales without server-side
  session storage and integrates naturally with Swagger's "Authorize"
  button.
- **Why availability is never a stored counter**: `totalStock` /
  `rentedStock` / `availableStock` are computed on every request from the
  `inventory` and `rental` tables (see `FilmService`,
  `InventoryRepository`, `RentalRepository`). This guarantees the number
  can never drift out of sync with reality.
- **Concurrency strategy**: `PESSIMISTIC_WRITE` locking
  (`SELECT ... FOR UPDATE`) on the candidate inventory rows during
  rental, plus a PostgreSQL **partial unique index**
  (`ux_rental_one_active_per_inventory`) as a database-level safety net
  that makes a double-active-rental on the same inventory item physically
  impossible, even if application logic were ever bypassed.
- **Why `ddl-auto=validate`**: the schema is version-controlled SQL
  (`database/schema.sql`), not something Hibernate improvises at startup -
  this matches how you'd manage a real production database.
