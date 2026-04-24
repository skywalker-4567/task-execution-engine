# Distributed Task Execution Engine

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-brightgreen?style=flat-square&logo=springboot)
![React](https://img.shields.io/badge/React-18-blue?style=flat-square&logo=react)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?style=flat-square&logo=postgresql)
![Redis](https://img.shields.io/badge/Redis-7-red?style=flat-square&logo=redis)
![Kafka](https://img.shields.io/badge/Kafka-latest-black?style=flat-square&logo=apachekafka)
![Docker](https://img.shields.io/badge/Docker-Compose-blue?style=flat-square&logo=docker)

A backend system for submitting, executing, and monitoring distributed tasks across multiple workers. Supports lease-based exclusive execution, DAG task dependencies, real-time WebSocket updates, Kafka event streaming, Prometheus metrics, and a React dashboard frontend.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Local Setup](#local-setup)
- [Configuration](#configuration)
- [API Reference](#api-reference)
- [WebSocket](#websocket)
- [Database Schema](#database-schema)
- [Redis Key Patterns](#redis-key-patterns)
- [Kafka Topics](#kafka-topics)
- [Worker Behavior](#worker-behavior)
- [Reaper](#reaper)
- [Metrics](#metrics)
- [System Test](#system-test)

---

## Features

- **Task Submission** — Submit typed tasks (`REPORT_GENERATION`, `DATA_EXPORT`, `ML_INFERENCE`)
- **Lease-based Execution** — Redis `SET NX PX` ensures only one worker executes a task at a time
- **Worker Heartbeat** — Workers extend lease every 5 seconds to signal liveness
- **Retry with Backoff** — Exponential backoff, max 3 retries before permanent failure
- **Stale Task Reaper** — Resets orphaned `IN_PROGRESS` tasks with no active Redis lease
- **DAG Dependencies** — Tasks can depend on other tasks; execution blocked until dependencies complete
- **Task Cancellation** — Cancel `PENDING` or `IN_PROGRESS` tasks mid-execution
- **Priority Scheduling** — `HIGH`, `MEDIUM`, `LOW` priority with anti-starvation fairness
- **Backpressure** — Workers skip poll cycles when `IN_PROGRESS >= 10`
- **Task Timeout** — Tasks forcibly failed after 60 seconds of execution
- **Real-time Updates** — WebSocket (STOMP) pushes progress and completion events
- **Kafka Streaming** — Task lifecycle events published to Kafka; DLQ for permanently failed tasks
- **Observability APIs** — Live queue depth, worker health, execution history with latency
- **Admin Controls** — Pause/resume workers, manually trigger reaper
- **Prometheus Metrics** — Task counters and gauges at `/actuator/prometheus`
- **Fully Dockerized** — All services run with a single `docker-compose up`

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3.2.5, Java 17 |
| Frontend | React 18, Vite, STOMP + SockJS |
| Database | PostgreSQL 15 |
| Cache / Lease | Redis 7 |
| Messaging | Apache Kafka (Confluent) |
| Real-time | WebSocket (STOMP over SockJS) |
| Metrics | Micrometer + Prometheus |
| Containerization | Docker + Docker Compose |

---

## Architecture

```
Client (React Dashboard)
        │
        │  REST + WebSocket (STOMP)
        ▼
┌─────────────────────────────────────────┐
│           API Service (Spring Boot)     │
│   TaskController, AdminController,      │
│   ObservabilityController               │
└────────┬──────────────────┬─────────────┘
         │                  │
         ▼                  ▼
  PostgreSQL (JPA)     Redis (Lease + Heartbeat)
  Source of truth      SET NX PX / TTL 30s

         │
         ▼
┌─────────────────────────────────────────┐
│         Worker Service (Spring Boot)    │
│  Polls DB → Acquires Lease → Executes   │
│  Heartbeat every 5s → Publishes via WS  │
└────────┬──────────────────┬─────────────┘
         │                  │
         ▼                  ▼
   Kafka (Events)      Reaper (Scheduled)
   task.events         Resets stale tasks
   task.dlq            every 30s
```

---

## Project Structure

```
src/main/java/com/taskengine/backend/
├── config/
│   ├── KafkaConfig.java
│   ├── RedisConfig.java
│   ├── WebSocketConfig.java
│   └── CorsConfig.java
├── controller/
│   ├── TaskController.java
│   ├── ObservabilityController.java
│   └── AdminController.java
├── dto/
│   ├── request/
│   │   └── CreateTaskRequest.java
│   ├── response/
│   │   ├── TaskResponse.java
│   │   ├── SystemStatsResponse.java
│   │   └── WorkerHealth.java
│   └── TaskUpdatePayload.java
├── entity/
│   ├── Task.java
│   ├── TaskDependency.java
│   └── TaskExecutionHistory.java
├── enums/
│   ├── TaskStatus.java
│   └── TaskPriority.java
├── event/
│   └── TaskEvent.java
├── messaging/
│   ├── TaskEventProducer.java
│   └── TaskEventConsumer.java
├── metrics/
│   └── TaskMetrics.java
├── reaper/
│   └── Reaper.java
├── repository/
│   ├── TaskRepository.java
│   ├── TaskDependencyRepository.java
│   └── TaskExecutionHistoryRepository.java
├── service/
│   ├── DAGService.java
│   ├── LeaseService.java
│   ├── ObservabilityService.java
│   ├── TaskService.java
│   ├── TaskUpdatePublisher.java
│   └── WorkerControlService.java
├── worker/
│   └── Worker.java
└── BackendApplication.java

Root:
├── Dockerfile
├── .dockerignore
├── docker-compose.yml
├── pom.xml
├── LoadSimulator.java
└── src/main/resources/
    └── application.yml
```

---

## Local Setup

### Prerequisites

- Docker Desktop
- Java 17
- Maven 3.9+
- Node.js 18+ (for frontend)

### Steps

**1. Clone the repository:**
```bash
git clone https://github.com/your-username/task-execution-engine.git
cd task-execution-engine
```

**2. Build the backend image:**
```bash
docker build -t task-engine .
```

**3. Start all services:**
```bash
docker-compose up
```

**4. Access services:**

| Service | URL |
|---|---|
| Backend API | http://localhost:8080 |
| Frontend Dashboard | http://localhost:5173 |
| Prometheus Metrics | http://localhost:8080/actuator/prometheus |

### Local Development (without Docker)

```bash
# Start infra only
docker-compose up postgres redis zookeeper kafka

# Run backend
mvn spring-boot:run
```

### Load Simulation

```bash
# After backend is running
javac LoadSimulator.java
java LoadSimulator
```

Sends 100 tasks with 50–100ms delay between requests.

---

## Configuration

All config is in `src/main/resources/application.yml`. Environment variables override defaults — works both locally and inside Docker.

| Variable | Default | Description |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/taskdb` | PostgreSQL connection URL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | DB password |
| `SPRING_REDIS_HOST` | `localhost` | Redis host |
| `SPRING_REDIS_PORT` | `6379` | Redis port |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka broker addresses |

---

## API Reference

<details>
<summary><strong>Task APIs</strong></summary>

```
POST /tasks
Body: { "payload": { "type": "REPORT_GENERATION", "data": { "userId": "user-001" } } }
Response 200: { "taskId": "uuid", "status": "PENDING" }

GET /tasks/{taskId}
Response 200: { "taskId": "uuid", "status": "IN_PROGRESS", "result": null }

GET /tasks?status=PENDING
Response 200: [ { "taskId": "uuid", "status": "PENDING" } ]

POST /tasks/{taskId}/cancel
Response 200: task marked as FAILED
```

Supported task types: `REPORT_GENERATION`, `DATA_EXPORT`, `ML_INFERENCE`

Supported status filters: `PENDING`, `IN_PROGRESS`, `COMPLETED`, `FAILED`
</details>

<details>
<summary><strong>Observability APIs</strong></summary>

```
GET /admin/stats
Response 200:
{
  "pendingTasks": 5,
  "inProgressTasks": 2,
  "completedTasks": 48,
  "failedTasks": 3,
  "workers": [
    {
      "workerId": "uuid",
      "lastHeartbeat": 1714000000000,
      "activeTasks": 1,
      "totalProcessed": 20,
      "totalFailed": 2
    }
  ]
}
```
</details>

<details>
<summary><strong>Admin Control APIs</strong></summary>

```
POST /admin/workers/pause
Response 200: { "status": "workers paused" }

POST /admin/workers/resume
Response 200: { "status": "workers resumed" }

POST /admin/reaper/run
Response 200: { "status": "reaper triggered" }
```
</details>

<details>
<summary><strong>Metrics</strong></summary>

```
GET /actuator/prometheus
Response 200: plain text Prometheus metrics

Includes:
  tasks_created_total
  tasks_completed_total
  tasks_failed_total
  tasks_active (gauge)
```
</details>

---

## WebSocket

| Property | Value |
|---|---|
| Endpoint | `/ws` |
| Protocol | STOMP over SockJS |
| Subscribe topic | `/topic/task-updates` |

**Message format — progress update:**
```json
{
  "taskId": "uuid",
  "status": "IN_PROGRESS",
  "progress": 50,
  "result": null
}
```

**Message format — completion:**
```json
{
  "taskId": "uuid",
  "status": "COMPLETED",
  "progress": 100,
  "result": { "status": "done" }
}
```

---

## Database Schema

### tasks
| Column | Type | Notes |
|---|---|---|
| id | UUID | Primary key |
| status | VARCHAR | PENDING, IN_PROGRESS, COMPLETED, FAILED |
| payload | JSONB | Task input data |
| worker_id | VARCHAR | Assigned worker UUID |
| execution_id | UUID | Current execution ID |
| retry_count | INT | Default 0, max 3 |
| priority | VARCHAR | HIGH, MEDIUM, LOW |
| result_inline | JSONB | Task output (small results only) |
| result_ref | TEXT | Reserved, not used in Phase 1 |
| created_at | TIMESTAMP | — |
| updated_at | TIMESTAMP | — |

### task_execution_history
| Column | Type | Notes |
|---|---|---|
| id | UUID | Primary key |
| task_id | UUID | Reference to task |
| worker_id | VARCHAR | Worker that ran the task |
| execution_id | UUID | Execution reference |
| status | VARCHAR | COMPLETED or FAILED |
| start_time | TIMESTAMP | — |
| end_time | TIMESTAMP | — |
| duration_ms | BIGINT | Latency in milliseconds |

### task_dependencies
| Column | Type | Notes |
|---|---|---|
| id | UUID | Primary key |
| task_id | UUID | The dependent task |
| depends_on_task_id | UUID | Must be COMPLETED before task runs |
| created_at | TIMESTAMP | — |

---

## Redis Key Patterns

| Key | Value | Purpose |
|---|---|---|
| `task:{taskId}:lease` | workerId | Exclusive task lock — TTL 30s |
| `worker:{workerId}:heartbeat` | epoch ms timestamp | Worker liveness signal |
| `worker:{workerId}:stats` | JSON string | Active/processed/failed counts |

---

## Kafka Topics

| Topic | Events | Notes |
|---|---|---|
| `task.events` | `TASK_CREATED`, `TASK_STARTED`, `TASK_COMPLETED`, `TASK_FAILED` | Full task lifecycle |
| `task.dlq` | Failed task payload | Published when `retry_count > 3` |

**Event payload structure:**
```json
{
  "eventId": "uuid",
  "type": "TASK_COMPLETED",
  "taskId": "uuid",
  "workerId": "uuid",
  "timestamp": "2026-04-24T10:00:00Z"
}
```

---

## Worker Behavior

1. Polls DB every **5 seconds** for `PENDING` tasks
2. Skips poll cycle if `IN_PROGRESS >= 10` (backpressure)
3. Checks DAG readiness — skips task if dependencies not `COMPLETED`
4. After 3 consecutive `HIGH` priority tasks, fetches `MEDIUM`/`LOW` only (anti-starvation)
5. Attempts Redis lease: `SET task:{taskId}:lease {workerId} NX PX 30000`
6. On lease acquired: updates DB to `IN_PROGRESS`, starts async execution thread
7. Sends heartbeat every **5 seconds** — extends Redis lease + stores timestamp
8. On completion: updates DB to `COMPLETED`, publishes WebSocket + Kafka event
9. On failure: increments retry count, applies exponential backoff (`2^n` seconds)
10. After 3 failures: marks `FAILED`, publishes to Kafka DLQ
11. On timeout (60s): stops heartbeat, releases lease, marks `FAILED`
12. On cancellation: stops heartbeat, releases lease, marks `FAILED`

---

## Reaper

The Reaper is a scheduled component that recovers orphaned tasks.

**Trigger conditions:**
- `status = IN_PROGRESS`
- `updated_at < NOW() - 60 seconds`
- No active Redis lease for the task

**Action:** Resets task to `PENDING` for re-execution.

**Schedule:** Runs automatically every **30 seconds**.

**Manual trigger:** `POST /admin/reaper/run`

---

## Metrics

Available at `GET /actuator/prometheus`

| Metric | Type | Description |
|---|---|---|
| `tasks_created_total` | Counter | Total tasks submitted |
| `tasks_completed_total` | Counter | Total tasks completed successfully |
| `tasks_failed_total` | Counter | Total tasks permanently failed |
| `tasks_active` | Gauge | Tasks currently being executed |

---

## System Test

Import the test collection directly into Postman or run via curl.

**Recommended test order:**

| # | Method | Endpoint | Expected Status |
|---|---|---|---|
| 1 | POST | `/tasks` | 200 — `PENDING` |
| 2 | GET | `/tasks/{taskId}` | 200 — `PENDING` or `IN_PROGRESS` |
| 3 | GET | `/tasks?status=PENDING` | 200 — array |
| 4 | GET | `/tasks?status=IN_PROGRESS` | 200 — array |
| 5 | GET | `/tasks?status=COMPLETED` | 200 — array |
| 6 | GET | `/tasks?status=FAILED` | 200 — array |
| 7 | POST | `/tasks/{taskId}/cancel` | 200 — task marked FAILED |
| 8 | GET | `/admin/stats` | 200 — stats object |
| 9 | POST | `/admin/workers/pause` | 200 — paused message |
| 10 | POST | `/tasks` (while paused) | 200 — stays `PENDING` |
| 11 | POST | `/admin/workers/resume` | 200 — resumed message |
| 12 | POST | `/admin/reaper/run` | 200 — reaper triggered |
| 13 | GET | `/actuator/prometheus` | 200 — plain text metrics |
| 14 | GET | `/tasks/invalid-uuid` | 400 or 500 |
| 15 | GET | `/tasks/00000000-0000-0000-0000-000000000000` | 404 or 500 |

---

## Author

**Utkarsh** — [@skywalker-4567](https://github.com/skywalker-4567)
