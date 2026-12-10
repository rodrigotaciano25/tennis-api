# Tennis API

A REST API for tennis players and matches, built with Spring Boot, PostgreSQL and JWT authentication. It is a backend-only practice project: layered architecture, relational modelling with JPA, DTOs, validation and centralised error handling.

## Features

- Register and log in; the API is protected by **stateless JWT authentication** (Spring Security, jjwt).
- Players: list, get by id, create (input validated with Bean Validation).
- Matches: create, list, get by id, filter by tournament, delete. A match has many players (many-to-many) and one winner (many-to-one).
- DTOs and a mapper keep entities out of most responses.
- A global exception handler returns a consistent `ApiError` for 404s and validation errors.
- PostgreSQL (and pgAdmin) through Docker Compose.

## Tech stack

Java 17, Spring Boot (Web, Data JPA, Security, Validation), PostgreSQL, jjwt, Lombok, Maven, JUnit 5 and Mockito.

## Project structure

```
src/main/java/com/rodrigo/tennisapi
├── auth/         register and authenticate endpoints and DTOs
├── config/       security configuration, JWT filter and JwtService
├── controller/   PlayerController, MatchController
├── dto/          request and response objects
├── entity/       Player, Match
├── exception/    ApiError, ResourceNotFoundException, RestExceptionHandler
├── mapper/       PlayerMapper
├── repository/   Spring Data repositories
├── service/      business logic
└── user/         User and Role
```

## Getting started

### Requirements

- JDK 17
- Docker

### Configuration

Copy `.env.example` to `.env` and fill it in. `docker compose` reads that file; the app reads the same values from the environment.

| Variable | Description |
|---|---|
| `DB_PASSWORD` | PostgreSQL password (used by Docker and by the app) |
| `PGADMIN_PASSWORD` | pgAdmin password |
| `JWT_SECRET` | Base64 string of at least 32 bytes. Generate one with `openssl rand -base64 32` |

### Run

```bash
cp .env.example .env              # then edit the values
docker compose up -d              # PostgreSQL on :5432, pgAdmin on :8081

export DB_PASSWORD=...            # same value as in .env
export JWT_SECRET=...
./mvnw spring-boot:run
```

On Windows PowerShell, use `$env:DB_PASSWORD="..."` and `$env:JWT_SECRET="..."` instead of `export`.

The API starts on `http://localhost:8080`.

### Test

```bash
./mvnw test
```

The tests do not need a database: services are tested with Mockito and `JwtService` on its own. The `@SpringBootTest` context test is disabled because it needs PostgreSQL and the variables above.

## API overview

Everything except `/api/v1/auth/**` needs the header `Authorization: Bearer <token>`.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/auth/register` | Create a user |
| POST | `/api/v1/auth/authenticate` | Log in and get a JWT |
| GET | `/api/v1/players` | List players |
| GET | `/api/v1/players/{id}` | Get a player |
| POST | `/api/v1/players` | Create a player |
| GET | `/api/v1/matches` | List matches |
| GET | `/api/v1/matches/{id}` | Get a match |
| GET | `/api/v1/matches/tournament/{name}` | Matches in a tournament |
| POST | `/api/v1/matches` | Create a match |
| DELETE | `/api/v1/matches/{id}` | Delete a match |

## Known limitations

- Creating a match takes the `Match` entity directly instead of a DTO.
- Lists are not paginated.
- `ddl-auto: update` is fine for development, but a real deployment should use migrations (Flyway or Liquibase).
- There are no controller or integration tests yet.

## Author

Rodrigo Taciano: [LinkedIn](https://linkedin.com/in/rodrigo-taciano) · [GitHub](https://github.com/rodrigotaciano25)
