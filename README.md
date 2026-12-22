# ShipmentPlatform
# 🚚 Shipment Platform

A modular shipment management backend built using **Java 21, Spring Boot, Spring Security, and PostgreSQL**.

The project focuses on building a secure and scalable shipment management system with separate services for authentication, shipment operations, and shipment rating.

## 🏗️ Project Structure

The application is organized as a Maven multi-module project.

```text
shipment-platform/
├── common-events/
├── auth-server/
├── shipment-service/
├── rating-service/
└── pom.xml
```

| Module | Description |
|---|---|
| `common-events` | Shared event contracts and common components |
| `auth-server` | Authentication using OAuth 2.0 and OpenID Connect |
| `shipment-service` | Shipment and location management |
| `rating-service` | Shipment pricing and rating calculations |

## ⚙️ Technologies Used

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- OAuth 2.0 / OpenID Connect
- PostgreSQL
- Flyway
- Maven
- Docker

## 🚀 Implemented Features

### Authentication & Security
- Configured a dedicated authentication server.
- Integrated OAuth 2.0 and OpenID Connect.
- Implemented JWT bearer-token authentication for secured REST APIs.
- Configured shipment service as a protected resource server.

### Shipment Management
- Implemented shipment management using REST APIs.
- Designed shipment and location database entities.
- Established origin and destination references using location IDs.
- Implemented shipment status management using Java enums with integer identifiers.

### Shipment Status Management

Shipment statuses are represented using Java enums, with integer identifiers persisted in the database.

| ID | Status |
|---|---|
| 1000 | CREATED |
| 1100 | RATING_PENDING |
| 1200 | RATED |
| 1300 | RATING_FAILED |

### Database Management
- Integrated PostgreSQL for persistence.
- Configured Flyway for database schema versioning.
- Created database migrations for shipment and location tables.
- Added database constraints and indexes.

### Shipment Rating
- Designed a separate rating service.
- Worked on distance-based shipment pricing logic.
- Separated pricing responsibilities from shipment management.

## 🗄️ Database

The shipment database includes:

- **Shipment:** Stores shipment reference, origin, destination, weight, status, estimated price, and timestamps.
- **Location:** Stores location information used as shipment origin and destination.

Database schema changes are managed through Flyway migrations.

## ▶️ Build & Run

Build the complete Maven project:

```bash
mvn clean install
```

Run individual services:

```bash
mvn -pl auth-server spring-boot:run
mvn -pl shipment-service spring-boot:run
mvn -pl rating-service spring-boot:run
```

## 🎯 Project Objective

The objective is to build a real-world shipment management backend while applying enterprise Java development practices, including modular architecture, secure API development, database design, service separation, and maintainable business logic.

# ShipmentPlatform Load Testing & Resource Summary

Load tests were executed with **Grafana k6** against `POST http://localhost:8081/shipment` (`shipment_creation_flow`) while running the full stack locally on **Docker Desktop (Windows / WSL2)**.

## Environment & Memory Footprint

Total configured container memory across the stack is **3.44 GiB** (`1024 MiB + 512 MiB + 768 MiB + 900 MiB + 512 MiB`).

| Service | Container | Memory Limit | Observed Usage (During Load) | Notes |
| :--- | :--- | :--- | :--- | :--- |
| Shipment API | `shipment-service` | 1 GiB | ~485–606 MiB (~47–59%) | Java/Spring Boot (`java -jar app.jar`), port `8081`[cite: 1] |
| Kafka Broker | `shipment-kafka` | 900 MiB | ~369–505 MiB (~41–56%) | `apache/kafka:3.9.0` (KRaft), port `9092`[cite: 1] |
| Database | `shipment-postgres` | 768 MiB | ~131–165 MiB (~17–21%) | `postgres:17-alpine`, port `5432`[cite: 1] |
| Rating API | `rating-service` | 512 MiB | ~163–203 MiB (~32–40%) | Port `8082`[cite: 1] |
| Auth Server | `auth-server` | 512 MiB | ~141–240 MiB (~27–47%) | OAuth2/JWT, port `9000`[cite: 1] |

## Key Load Test Results (k6)

Thresholds evaluated: `http_req_duration` `p(95) < 1000ms` and `http_req_failed` `rate < 1%`.

| Run | VUs / Iterations | Throughput | `p(95)` | Failure Rate | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Baseline (pre-tuning) | 300 / 10k | ~1,241 req/s | 666.17ms | 0.33% (34) | Pass |
| Baseline (pre-tuning) | 400 / 20k | ~1,323 req/s | 696.68ms | 0.86% (174) | Pass (near limit) |
| Baseline (pre-tuning) | 500 / 30k | ~1,078 req/s | 1.13s | 0.79% (238) | Fail (`p95`) |
| Post-tuning | 300 / 10k | ~745 req/s | 857.94ms | 0.40% (41) | Pass |
| Post-tuning | 400 / 10k | ~889 req/s | 973.15ms | 1.67% (168) | Fail (error rate) |
| Post-tuning | 500 / 10k | ~578 req/s | 1.90s | 2.05% (206) | Fail (both) |

## Findings & Caveats

- **Recommended local sign-off ceiling:** **300 VUs** under Docker Desktop (passes both latency and error thresholds).
- **Primary bottleneck is CPU, not RAM:** During peak runs, `shipment-service` (~302–397% CPU) and `shipment-postgres` (~96–207% CPU) saturated available cores before hitting memory limits[cite: 1].
- **Compose CPU limits traded throughput for stability:** Adding `cpus:` and pool caps reduced error spikes at 300 VUs but lowered peak throughput compared to the initial untuned run.
- **Residual `Status: 0` errors:** A small number of connection-refused/reset errors persisted (`min=0s`), consistent with burst queuing across Docker Desktop / WSL2 port forwarding.

