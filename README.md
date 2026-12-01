# Ticket Booking System

A movie ticket booking backend built as Spring Boot microservices. It solves one hard problem: **when thousands of users try to book the same seat at the same moment, exactly one of them gets it.**

> **Status:** 🚧 Work in progress. This README describes the target design and is updated as each part is built. See the [Roadmap](#roadmap) for what's done.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-blue)
![Redis](https://img.shields.io/badge/Redis-DC382D)
![Kafka](https://img.shields.io/badge/Kafka-231F20)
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

- **Backend:** Java 21, Spring Boot 3, Spring Cloud Gateway, Spring Security + JWT, Spring Data JPA / Hibernate
- **Data:** PostgreSQL (one schema per service), Flyway migrations, Redis
- **Messaging:** Apache Kafka
- **Resilience:** Resilience4j
- **Testing:** JUnit 5, Mockito, Testcontainers
- **Frontend:** React + Vite
- **DevOps:** Docker Compose, GitHub Actions, Maven

## Key design decisions

- **Seats are held in Redis with a TTL.** Only one user can lock a seat at a time, and the lock expires on its own if the user leaves.
- **The database is the final safeguard.** A unique constraint on sold seats means a double booking can't happen, even if a Redis lock fails.
- **Optimistic locking** (`@Version`) on bookings catches updates that collide.
- **Payments are idempotent.** The booking id is the idempotency key, so a double-clicked "Pay" button charges only once. The amount always comes from booking-service, never from the client.
- **No Eureka or Config Server.** Docker Compose service names already give service discovery, which keeps the setup small.
- **Consistent error responses** use RFC 7807 Problem Details.

## Project structure

```
ticket-booking-system/
├── pom.xml                  # parent POM (Java 21, Spring Boot 3.x)
├── docker-compose.yml       # Postgres, Redis, Kafka
├── common/                  # shared DTOs, events, exceptions
├── api-gateway/
├── auth-service/
├── catalog-service/
├── booking-service/
├── payment-service/
├── notification-service/
├── frontend/                # React + Vite
├── docs/                    # architecture diagram, demo GIF
└── .github/workflows/ci.yml
```

## Getting started

### Prerequisites

| Tool | Version |
| --- | --- |
| JDK | 21 |
| Maven | 3.9+ |
| Node.js | 20 LTS |
| Docker Desktop | latest |

Check them with:

```bash
java -version
mvn -v
node -v
docker --version
```

### Run locally

> These steps will work once the services are built. They are kept here so the setup is easy to follow.

```bash
# 1. Clone
git clone https://github.com/subh1503/ticket-booking-system.git
cd ticket-booking-system

# 2. Start Postgres, Redis and Kafka
docker compose up -d

# 3. Build all modules
mvn clean install

# 4. Run a service (repeat for each one)
mvn -pl auth-service spring-boot:run

# 5. Start the frontend
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. All API calls go through the gateway at http://localhost:8080.

Health check for any service: `http://localhost:<port>/actuator/health` should return `{"status":"UP"}`.

## API overview

_To be filled in as the endpoints are built._

## Roadmap

- [x] Dev environment and repository setup
- [ ] Multi-module Maven project, Docker Compose for Postgres / Redis / Kafka
- [ ] auth-service: sign up, login, JWT
- [ ] api-gateway: routing and JWT validation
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
