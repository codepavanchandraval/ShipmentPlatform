# ShipmentPlatform
A platform where Shipments gets processed  and uses Rating service to get the rate using Kafka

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

