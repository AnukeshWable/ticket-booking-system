# Event Ticket Booking Platform

A small event ticket booking platform: browse events, pick seats on a seat map, hold them for 10 minutes and pay (mock).
The focus is on correctness under concurrency: **no double-booked seats**, **idempotent payments** and **automatic hold expiry**.

> 🚧 Work in progress. Sections marked _TODO_ are filled in as each phase is built.

## Tech stack

| Layer | Tech |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Web, Spring Data JPA (Hibernate), Bean Validation, springdoc-openapi |
| Database | MySQL 8.4 |
| Security | _TODO (Phase 2)_: Spring Security + JWT |
| Messaging / cache | _TODO (Phase 5)_: Kafka (KRaft), Redis |
| Testing | JUnit 5, Mockito, Testcontainers |
| Frontend | _TODO (Phase 4)_: Angular |
| Infra | Docker Compose |

## Architecture

Modular monolith: one Spring Boot app split into packages `auth`, `catalog`, `booking`, `payment`, `notification`, `common`.

_TODO: Mermaid architecture diagram (Phase 5)._

## Booking flow

_TODO: hold → pay → confirm / expire (Phase 3)._

## Running locally

Prerequisites: JDK 21, Docker Desktop.

```bash
# 1. Start MySQL (exposed on localhost:3308)
docker compose up -d

# 2. Run the backend (http://localhost:8080)
cd backend
./mvnw spring-boot:run
```

API docs: http://localhost:8080/swagger-ui.html

## Screenshots

_TODO (Phase 5)._
