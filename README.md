# ToDo Application (Spring Boot REST API)

Backend ToDo application built with Spring Boot + Spring Data JPA. It exposes a small REST API to create, read, update, delete, and complete ToDo items, backed by a relational database (PostgreSQL by default).

## Features / Functionalities

- Create a single ToDo
- Create multiple ToDos in one request
- Fetch all ToDos
- Fetch a ToDo by `id`
- Filter ToDos by completion status (completed vs not completed)
- Update a ToDo (title, description, completed)
- Mark a ToDo as completed
- Delete a ToDo by `id`
- Clear (delete) all ToDos
- Get ToDo count
- Spring Boot Actuator endpoints enabled (`/actuator/**`)
- CORS configured for a local frontend at `http://localhost:5173`

## Tech Stack

- Java 22
- Spring Boot 3.3.2
- Spring Web (REST)
- Spring Data JPA (persistence)
- PostgreSQL (default) and H2 (optional)
- Lombok
- Spring Boot Actuator

## Prerequisites

- JDK 22 installed (`java -version` should show 22.x)
- Docker Desktop (recommended for local Postgres + running the app via Docker)
- Maven in PATH (`mvn -v`) if you want to run from the terminal (IntelliJ can also run Maven using its bundled Maven)

## Quick Start (Docker)

Starts PostgreSQL + the API (and an optional Adminer UI).

```powershell
docker compose up --build -d
```

Optional: copy `.env.example` to `.env` to override `POSTGRES_USER` / `POSTGRES_PASSWORD` for Docker Compose.

URLs:
- API: `http://localhost:8080`
- Actuator health: `http://localhost:8080/actuator/health`
- Adminer (optional): `http://localhost:8081`

Stop:

```powershell
docker compose down
```

## Configuration

The app is configured via Spring profiles:

- Base defaults: `src/main/resources/application.properties`
- Local overrides: `src/main/resources/application-local.properties`
- UAT overrides: `src/main/resources/application-uat.properties`
- Prod overrides: `src/main/resources/application-prod.properties`

### Database (PostgreSQL - default)

For local development, the default profile is `local` and the app expects PostgreSQL on your machine:

- URL: `jdbc:postgresql://localhost:5432/todoapp_local`
- Username: `postgres`
- Password: `abc123`

Create the database(s) before starting the app:

```sql
CREATE DATABASE todoapp_local;
CREATE DATABASE todoapp_uat;
CREATE DATABASE todoapp_prod;
```

Docker alternative (recommended for local; see "Local PostgreSQL (Docker)").

Note: In the `local` profile, `src/main/resources/data.sql` runs on startup and currently truncates the `todo` table. In `uat`/`prod` profiles, SQL init is disabled by default.

### Database (H2 - optional)

For tests, this repo uses an embedded in-memory database (see "Tests"). For running the app with H2 locally, add datasource settings under a dedicated profile (for example `application-h2.properties`) and run with `SPRING_PROFILES_ACTIVE=h2`.

## How To Run

### Run Locally (Manual)

You need a running database for the `local` profile.

Option A: start Postgres with Docker (recommended):

```powershell
docker compose up -d db
```

Option B: use your own local Postgres and create `todoapp_local`.

Run the API (from repo root):

```powershell
mvn spring-boot:run
```

The API will be available at:

- `http://localhost:8080`

## API Endpoints

Base path: `/todos`

- `GET /todos/test` - health/test message
- `GET /todos/getAll` - get all ToDos
- `GET /todos/get?id={id}` - get ToDo by id
- `GET /todos/getCompleted?isCompleted={true|false}` - get completed or not-completed ToDos
- `POST /todos/create` - create a single ToDo (JSON body)
- `POST /todos/createMultipleToDos` - create multiple ToDos (JSON array body)
- `PUT /todos/update?id={id}` - update a ToDo by id (JSON body)
- `DELETE /todos/delete?id={id}` - delete a ToDo by id
- `DELETE /todos/clearAll` - delete all ToDos
- `GET /todos/count` - returns ToDo count
- `GET /todos/complete?id={id}` - mark a ToDo as completed

### Example Requests (curl)

Create:

```bash
curl -X POST "http://localhost:8080/todos/create" \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Buy milk\",\"description\":\"2 liters\",\"completed\":false}"
```

Get all:

```bash
curl "http://localhost:8080/todos/getAll"
```

## Postman Collection

A Postman collection is included at `src/main/resources/postman/ToDo_Application.postman_collection.json`.

## Actuator

Actuator endpoints are exposed (see `management.endpoints.web.exposure.include=*`):

- `GET /actuator`
- `GET /actuator/health`

## Tests

Run tests with:

```powershell
mvn test
```

The controller tests are integration-style (`SpringBootTest` with a random port). They run under the `test` Spring profile and use an embedded in-memory database via `src/test/resources/application-test.properties`, so they do not require PostgreSQL.

## Troubleshooting

- `mvn` is not recognized: install Maven and ensure `mvn -v` works, or run the app from your IDE by starting `src/main/java/com/example/todoApplication/ToDoApplication.java`.
- `Picked up JAVA_TOOL_OPTIONS: -Dfile.encoding=IBM437`: this comes from an OS environment variable (`JAVA_TOOL_OPTIONS`) and is picked up by the JVM for every run. It is informational, but can cause encoding surprises; prefer `UTF-8` if you don't need IBM437.
- `Unable to determine Dialect without JDBC metadata`: the app/tests could not connect to the configured database. Start Postgres (or run tests using the `test` profile).
## Spring Profiles (local/UAT/PROD)

- Default profile is `local` (`src/main/resources/application.properties:6`).
- Run locally with: `SPRING_PROFILES_ACTIVE=local`
- Run in UAT with: `SPRING_PROFILES_ACTIVE=uat`
- Run in PROD with: `SPRING_PROFILES_ACTIVE=prod`

Environment variables used in UAT/PROD:
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `CORS_ALLOWED_ORIGIN_PATTERNS` (optional)

## Local PostgreSQL (Docker)

This repo uses Docker Compose to run a local PostgreSQL server (one server instance) and optionally an Adminer web UI.

How the Postgres container maps to "server" and "databases":
- The `db` service in `docker-compose.yml` runs a single PostgreSQL server process inside a container.
- That one server can host many databases at the same time (for example `todoapp_local`, `todoapp_uat`, `todoapp_prod`).
- The container is exposed to your Windows host on `localhost:5432`, so tools on your machine (your app, psql, DBeaver) connect to it like a normal local server.
- Data persists in the named volume `postgres_data`. Container restarts do not reset your DBs.

Why/how databases get created automatically:
- The official `postgres` image runs any scripts in `/docker-entrypoint-initdb.d` only when it initializes a brand-new empty data directory (first time the volume is created).
- This repo mounts `docker/postgres/initdb/01-create-databases.sh` into that folder (see `docker-compose.yml`). On first init it creates:
  - `todoapp_local`
  - `todoapp_uat`
  - `todoapp_prod`
- If you already have an existing `postgres_data` volume, the init scripts will not run again. In that case, create DBs manually (commands below).

Connect from the Spring Boot app (default `local` profile already uses this):
- JDBC URL: `jdbc:postgresql://localhost:5432/todoapp_local`
- Username: `postgres`
- Password: `abc123`

Start the local server:
- `docker compose up -d db` (Postgres only)
- `docker compose up -d` (Postgres + API + Adminer)

Adminer UI (optional):
- Open `http://localhost:8081`
- In Adminer, the "Server" should be `db` because Adminer runs in a container and connects to Postgres over the Compose network.

Create the databases manually (if the volume already existed):
- `docker compose exec db psql -U postgres -c "CREATE DATABASE todoapp_local;"`
- `docker compose exec db psql -U postgres -c "CREATE DATABASE todoapp_uat;"`
- `docker compose exec db psql -U postgres -c "CREATE DATABASE todoapp_prod;"`

Verify what exists:
- `docker compose exec db psql -U postgres -c "\\l"`

Switch which DB the app uses (local machine):
- Set `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/todoapp_uat` (or `_local`, `_prod`)

Danger zone:
- `docker compose down -v` deletes the `postgres_data` volume and wipes all databases/data.
