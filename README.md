# Ticket Booking System

A movie ticket booking backend built as Spring Boot microservices. It solves one hard problem: **when thousands of users try to book the same seat at the same moment, exactly one of them gets it.**

> **Status:** 🚧 Work in progress. The project skeleton is done, users can register and log in (JWT), and the API gateway routes requests to the services. Catalog, booking and payment come next. See the [Roadmap](#roadmap).

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-6DB33F)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.0.3-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Redis](https://img.shields.io/badge/Redis-7-DC382D)
![Kafka](https://img.shields.io/badge/Kafka-3.8-231F20)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)

---

## What it does

1. A user signs up and logs in.
2. They browse movies, theatres and shows.
3. They pick seats on a seat map, and those seats are **held for 10 minutes**.
4. They pay, and get a booking confirmation.
5. If they don't pay in time, the seats are **released automatically** for others.

## Architecture

```mermaid
flowchart LR
    FE[Frontend<br/>React + Vite] --> GW[API Gateway<br/>JWT · rate limiting]
    GW --> AUTH[auth-service]
    GW --> CAT[catalog-service]
    GW --> BOOK[booking-service]
    GW --> PAY[payment-service]

    BOOK -- seat locks --> REDIS[(Redis)]
    GW -- rate limits --> REDIS
    BOOK <-- events --> KAFKA{{Kafka}}
    PAY <-- events --> KAFKA
    KAFKA --> NOTIF[notification-service]

    AUTH --> PG[(PostgreSQL)]
    CAT --> PG
    BOOK --> PG
    PAY --> PG
```

The frontend only talks to the gateway. **booking-service is the core:** it locks seats in Redis and coordinates payment with the other services through Kafka events (a saga).

## Services

| Service | Port | What it does | Storage |
| --- | --- | --- | --- |
| `api-gateway` | 8080 | Single entry point: checks the JWT, rate limits, routes requests | Redis (rate limits) |
| `auth-service` | 8081 | Sign up, login, issue JWTs | PostgreSQL `auth` schema |
| `catalog-service` | 8082 | Movies, theatres, screens, shows, seat layouts | PostgreSQL `catalog` schema |
| `booking-service` | 8083 | Seat holds, booking lifecycle, saga coordinator | PostgreSQL `booking` schema + Redis locks |
| `payment-service` | 8084 | Mock payments with idempotent callbacks | PostgreSQL `payment` schema |
| `notification-service` | 8085 | Reads Kafka events and sends emails (or logs them) | — |
| `frontend` | 5173 | React app: shows, seat map, checkout | — |

## Tech stack

| Area | Technology | Version |
| --- | --- | --- |
| Language | Java (Eclipse Temurin) | 21 |
| Framework | Spring Boot | 3.5.16 |
| Gateway | Spring Cloud Gateway (WebFlux) | Spring Cloud 2025.0.3 |
| Security | Spring Security + JWT | via Boot |
| Persistence | Spring Data JPA / Hibernate, Flyway | via Boot |
| Database | PostgreSQL (one schema per service) | 16 |
| Cache / locks | Redis | 7 |
| Messaging | Apache Kafka (KRaft, no Zookeeper) | 3.8.0 |
| Build | Maven (wrapper included) | 3.9+ / wrapper 3.10.2 |
| Testing | JUnit 5, Mockito, Spring Boot Test; Testcontainers planned | via Boot |
| Resilience | Resilience4j | planned |
| Frontend | React + Vite | planned |
| DevOps | Docker Compose; GitHub Actions planned | — |

Dependencies per service:

| Module | Main dependencies |
| --- | --- |
| `common` | Jakarta Validation API, Lombok (plain library, not runnable) |
| `api-gateway` | `spring-cloud-starter-gateway-server-webflux`, Actuator |
| `auth-service` | Web, Data JPA, Validation, Security, Actuator, Flyway, PostgreSQL, Lombok |
| `catalog-service` | Web, Data JPA, Validation, Actuator, Flyway, PostgreSQL, Lombok |
| `booking-service` | catalog's set + Data Redis, Spring Kafka |
| `payment-service` | catalog's set + Spring Kafka |
| `notification-service` | Spring Kafka, Mail, Actuator |

## Key design decisions

- **Seats are held in Redis with a TTL.** Only one user can lock a seat at a time, and the lock expires on its own if the user leaves.
- **The database is the final safeguard.** A unique constraint on sold seats means a double booking can't happen, even if a Redis lock fails.
- **Optimistic locking** (`@Version`) on bookings catches updates that collide.
- **Payments are idempotent.** The booking id is the idempotency key, so a double-clicked "Pay" button charges only once. The amount always comes from booking-service, never from the client.
- **No Eureka or Config Server.** Docker Compose service names already give service discovery, which keeps the setup small.
- **Consistent error responses** use RFC 7807 Problem Details.
- **One Postgres database, one schema per service.** Each service reads and writes only its own schema. Flyway owns every table (`ddl-auto: validate`).
- **Everything runs in UTC.** Times are stored in UTC and converted to the user's time zone only for display.

## Project structure

```
ticket-booking-system/
├── pom.xml                  # parent POM: Spring Boot 3.5.16, Java 21, Spring Cloud 2025.0.3
├── mvnw, mvnw.cmd, .mvn/    # Maven wrapper (no Maven install needed)
├── docker-compose.yml       # Postgres 16, Redis 7, Kafka 3.8
├── common/                  # shared DTOs, events, exceptions
├── api-gateway/             # :8080
├── auth-service/            # :8081
├── catalog-service/         # :8082
├── booking-service/         # :8083
├── payment-service/         # :8084
├── notification-service/    # :8085
├── frontend/                # React + Vite (planned)
├── docs/                    # architecture diagram, demo GIF (planned)
└── .github/workflows/ci.yml # CI (planned)
```

Each service follows the standard layout: `src/main/java/com/ticket/booking/<service>/` for code, `src/main/resources/application.yml` for config, and `src/main/resources/db/migration/` for Flyway SQL scripts.

## Getting started

### Prerequisites

| Tool | Version |
| --- | --- |
| JDK | 21 |
| Maven | 3.9+ (optional: use the included `mvnw`) |
| Docker Desktop | latest (on Windows: WSL 2 + virtualization enabled in BIOS) |
| Node.js | 20 LTS (only for the frontend, later) |

Check them with:

```bash
java -version
mvn -v
node -v
docker --version
```

### Run locally

```bash
# 1. Clone
git clone https://github.com/subh1503/ticket-booking-system.git
cd ticket-booking-system

# 2. Start Postgres, Redis and Kafka
docker compose up -d
docker compose ps            # postgres and redis should show "healthy"

# 3. Build all modules and run the tests (needs step 2)
./mvnw clean install         # Windows PowerShell: .\mvnw.cmd clean install

# 4. Run the services (one terminal each)
./mvnw -pl auth-service spring-boot:run
./mvnw -pl api-gateway spring-boot:run
```

Then call the API through the gateway, e.g. `POST http://localhost:8080/api/auth/register` (see [API overview](#api-overview)).

Infrastructure started by Docker Compose:

| Container | Address | Credentials |
| --- | --- | --- |
| `ticketing-postgres` | `localhost:5432`, database `ticketing` | `app` / `app` (local dev only) |
| `ticketing-redis` | `localhost:6379` | — |
| `ticketing-kafka` | `localhost:9092` | — |

Check that a service is up: `http://localhost:<port>/actuator/health` should return `{"status":"UP"}`.

Stop everything: `docker compose down` keeps the database data; `docker compose down -v` deletes it.

The frontend (`npm install && npm run dev` in `frontend/`, served at http://localhost:5173) is in progress. All API calls go through the gateway at http://localhost:8080.

## API overview

All endpoints are called through the gateway: `http://localhost:8080/api/...`. The gateway removes the `/api` prefix and forwards the request.

| Gateway path | Service |
| --- | --- |
| `/api/auth/**` | auth-service (8081) |
| `/api/catalog/**` | catalog-service (8082) |
| `/api/bookings/**` | booking-service (8083) |
| `/api/payments/**` | payment-service (8084) |

### Auth

| Method | Path | Body | Responses |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | `{ "email": "a@test.com", "password": "secret123" }` | `201` created · `409` email already registered · `400` invalid email or password not 8–20 characters |
| `POST` | `/api/auth/login` | `{ "email": "a@test.com", "password": "secret123" }` | `200` `{ "id": 1, "role": "USER", "token": "eyJ..." }` · `401` invalid email or password · `400` invalid input |

Passwords are stored as BCrypt hashes. The token is a JWT signed with HS256 (`sub` = user id, `role` claim, valid for 1 hour). It will be sent as `Authorization: Bearer <token>` once protected endpoints exist.

## Roadmap

- [x] Dev environment and repository setup
- [x] Multi-module Maven project (parent POM, 6 services + `common`, shared Maven wrapper)
- [x] Docker Compose for Postgres / Redis / Kafka
- [x] Service configuration: ports, datasource, schema per service, Redis, Kafka, Actuator health
- [x] auth-service: sign up, login, JWT
- [x] api-gateway: routing
- [ ] api-gateway: JWT validation
- [ ] catalog-service: movies, shows, seat layouts, seed data
- [ ] booking-service: Redis seat locks, hold / cancel, auto-expiry of held seats
- [ ] payment-service: mock payments, idempotency
- [ ] Kafka saga between booking and payment
- [ ] notification-service
- [ ] Rate limiting and Resilience4j
- [ ] Integration tests with Testcontainers
- [ ] React frontend: show list, seat map, checkout
- [ ] CI with GitHub Actions
- [ ] Demo GIF and architecture diagram in `docs/`

## Commit convention

This project uses [Conventional Commits](https://www.conventionalcommits.org/): `type(service): message`.

Examples: `feat(booking): hold seats with Redis lock`, `fix(auth): reject expired tokens`.
Types: `feat`, `fix`, `test`, `docs`, `chore`.

## License

This project is licensed under the [MIT License](LICENSE).
