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

- Java 22 (project compiles with `source/target=22` and `--enable-preview`)
- Spring Boot 3.3.2
- Spring Web (REST)
- Spring Data JPA (persistence)
- PostgreSQL (default) and H2 (optional)
- Lombok
- Spring Boot Actuator

## Prerequisites

- JDK 22 installed (`java -version` should show 22.x)
- Maven installed and available in PATH (`mvn -v`)
- PostgreSQL running locally (recommended), or Docker (optional)

## Configuration

The app is configured in `src/main/resources/application.properties`.

### Database (PostgreSQL - default)

By default, the app expects PostgreSQL:

- URL: `jdbc:postgresql://localhost:5432/todoapp`
- Username: `postgres`
- Password: `abc123`

Create the database before starting the app:

```sql
CREATE DATABASE todoapp;
```

Docker alternative (matches the defaults above):

```powershell
docker run --name todo-postgres -e POSTGRES_DB=todoapp -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=abc123 -p 5432:5432 -d postgres:16
```

Note: `src/main/resources/data.sql` is executed on startup and currently truncates the `todo` table. If you want to keep data between restarts, disable SQL init by setting `spring.sql.init.mode=never`.

### Database (H2 - optional)

H2 configuration exists in `src/main/resources/application.properties` but is commented out. To use H2, comment out the PostgreSQL block and uncomment the H2 block.

## How To Run

From the repo root:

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

The tests are integration-style (`SpringBootTest` with a random port) and expect the configured database to be available.

## Troubleshooting

- `mvn` is not recognized: install Maven and ensure `mvn -v` works, or run the app from your IDE by starting `src/main/java/com/example/todoApplication/ToDoApplication.java`.
- DB connection errors: ensure PostgreSQL is running and `todoapp` exists, or switch to H2 by updating `src/main/resources/application.properties`.
