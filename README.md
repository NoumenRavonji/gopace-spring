# go-pace api
Spring Boot REST API for importing and analysing running activities.

## Tech stack
Java 21, Spring Boot 4, Hibernate 7, PostgreSQL 18, Flyway, Docker

## Getting started

Requirements : Java 21, Docker
```bash
cp .env.example .env
docker compose up -d
./mvnw spring-boot:run
```

The API runs on localhost:8080

## Endpoints

| Method | Path             | Description  | Success |
|---|------------------|--------------|---|
| POST | `/api/runs`      | Create a run | 201 + `Location` |
| GET | `/api/runs`      | List runs    | 200 |
| GET | `/api/runs/{id}` | Run detail   | 200, 404 if missing |


##