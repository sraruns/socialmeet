# Meet - Social Network Backend

A Spring Boot backend for a social network supporting user profiles, visits, likes, and fraud detection.

---

## Testing with Postman

Import `postman_collection.json` (root of repo) into Postman.
All endpoints are pre-configured with example payloads and path variables.

### Bulk Insert section — reference sample CSV

Current:
> `POST /api/v1/users/bulk/csv` accepts a `multipart/form-data` CSV file (field: `file`)


## Requirements Checklist

| # | Requirement | Status |
|---|-------------|--------|
| 1 | **Database Design** — Relational schema for users, visits, likes; no Hibernate/JPA | ✅ H2 schema with 3 tables, pure JdbcTemplate |
| 2 | **Query Design** — Retrieve all profile visitors sorted appropriately | ✅ `GET /users/{id}/visitors` sorted by most recent visit |
| 3 | **Java Domain Model** — User class with name, age, extra fields | ✅ `User` entity with username, name, age, gender, social_status |
| 4 | **Validation & Data Integrity** — Input validation and consistency checks | ✅ Spring Validation annotations + duplicate/fraud guards |
| 5 | **Visit API** — `/user/visit` records user A visits user B | ✅ `POST /api/v1/users/{userId}/visits/{visitorUserId}` |
| 6 | **Like API** — `/user/like` records user A likes user B | ✅ `POST /api/v1/users/{userId}/likes/{likedUserId}` |
| 7 | **Fraud Detection** — Flag user after 100 visits + 100 likes within 10 min | ✅ Configurable via `fraud.threshold` / `fraud.time-window-minutes` |
| 8 | **Bulk Insert** — Efficient bulk data insertion without Hibernate/JPA | ✅ `POST /api/v1/users/bulk/csv` via JDBC batch insert |
| 9 | **Microservices Architecture** — Services, APIs, data flow, versioning, circuit breaking, eventual consistency | ✅ Documented below: 3-service split, event-driven fraud propagation, Resilience4j, URL versioning |

---

## Tech Stack

- Java 17, Spring Boot 4.0.3
- JdbcTemplate (no JPA/Hibernate); jOOQ configured for codegen
- H2 in-memory database
- Lombok, Spring Validation, OpenAPI/Swagger UI

---

## Running the App

```bash
./mvnw spring-boot:run
```

H2 Console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:socialmeet`

Swagger UI: `http://localhost:8080/swagger-ui.html`

---
## Running with Docker
 ### Build image
 docker build -t meet .
 ### Run container
 docker run -p 8080:8080 meet
 
## API Endpoints

Base path: `/api/v1/users`

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/users` | Register a new user |
| GET | `/api/v1/users` | Get all users |
| POST | `/api/v1/users/bulk/csv` | Bulk insert users from CSV (`multipart/form-data`, field: `file`) |
| POST | `/api/v1/users/{userId}/visits/{visitorUserId}` | Record user A visits user B |
| POST | `/api/v1/users/{userId}/likes/{likedUserId}` | User A likes user B |
| GET | `/api/v1/users/{userId}/visitors` | Get all visitors of a user (sorted by most recent) |

---

## Fraud Detection

A user is marked as **fraud** if they visit **and** like 100+ users within 10 minutes.

- Checked automatically after every like and visit
- Fraud users cannot perform further likes or visits
- Configurable via `application.yaml`: `fraud.threshold`, `fraud.time-window-minutes`

---

## Bulk Insert

`POST /api/v1/users/bulk/csv` accepts a `multipart/form-data` CSV file (field: `file`) with columns: `username, name, age, gender, social_status`

Uses JDBC batch insert — no ORM overhead.

---

## Database Schema

```
users               — id, username, name, age, gender, social_status, is_fraud, created_at
profile_visits      — id, user_id, visitor_user_id, visited_at      (unique per pair)
user_likes          — id, user_id, liked_user_id, liked_at          (unique per pair)
```

---

## Microservices Architecture

### Proposed Service Split

The monolith naturally splits into 3 services:

**1. User Service**
Handles user registration, profile retrieval, and bulk inserts.
Owns the `users` table.

**2. Interaction Service**
Handles visits and likes.
Owns `profile_visits` and `user_likes` tables.

**3. Fraud Service**
Detects and marks fraudulent users.
Listens to interaction events and applies fraud rules.

---

### How Fraud State Propagates

This is the core eventual consistency problem.

**Current monolith**: FraudService runs in the same JVM — it checks and marks fraud synchronously after each interaction.

**In microservices**, fraud detection is a separate service. The challenge: how does the Interaction Service know a user is fraud **before** allowing them to act?

**Solution: Event-driven with a local cache**

1. After each like/visit, Interaction Service publishes an `InteractionEvent` to a message broker (e.g. Kafka).
2. Fraud Service consumes events, runs fraud checks, and if threshold is hit, publishes a `UserFraudDetected` event.
3. Interaction Service subscribes to `UserFraudDetected` and stores fraud status in a **local table**.
4. Before processing any like/visit, Interaction Service checks its **local fraud table** — fast, no cross-service call needed.

**Tradeoff**: There's a small window (milliseconds) between fraud being detected and the event being consumed. In that window, a user could sneak in 1-2 extra interactions. This is an acceptable business tradeoff — it avoids tight coupling and keeps the Interaction Service available even if Fraud Service is down.

**Why not a synchronous REST call to Fraud Service on every request?**
- If Fraud Service is down, no one can interact — bad availability
- Adds latency to every request
- Tight coupling between services

---

### Circuit Breaking

Using **Resilience4j**:

- Interaction Service → User Service validation: **fail closed** — reject the request if User Service is unreachable. You can't interact with a user that can't be verified.
- Interaction Service → Fraud Service (if sync check is needed as fallback): **fail open** — allow the interaction and log it for audit. Availability is prioritised over perfect fraud blocking.

---

### API Versioning

Using **URL versioning**: `/api/v1/`, `/api/v2/`

- Simple, explicit, easy to route at the gateway level
- Old versions deprecated with `Deprecation` response header before removal

---

## Design Decisions

- **JdbcTemplate over jOOQ**: Schema is small (3 tables). JdbcTemplate is simpler and sufficient. jOOQ dependency is configured in `pom.xml` and would be preferred for a larger, more complex schema.
- **Fraud Detection**: Implemented per spec — a user is flagged only when they hit **both** 100 likes **and** 100 visits within 10 minutes. A stricter real-world rule would trigger on **either** threshold independently using **or** condition, reducing the window for a bot to evade detection
- **No JPA/Hibernate**: As required. Full control over SQL, no ORM overhead.
- **H2 in-memory**: For development and testing. Swap to PostgreSQL by changing `application.yaml`.
