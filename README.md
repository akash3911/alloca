# ReserveX: Concurrent Resource Allocation Engine

ReserveX is a high-concurrency resource reservation platform built with Java 21 and Spring Boot 3. It manages shared resources (meeting rooms, lab equipment, etc.) and prevents double-booking using advanced concurrency control mechanisms.

## Tech Stack
* **Java 21** & **Spring Boot 3**
* **PostgreSQL** (Database)
* **Flyway** (Migrations)
* **Docker** & **Docker Compose**
* **Maven** (Build)
* **JUnit 5** & **Mockito** (Testing)
* **GitHub Actions** (CI/CD)

## Architecture

```mermaid
graph TD
    Client[Client/API Consumer] --> Controller[REST Controller]
    Controller --> Service[Business Logic Service]
    Service --> Repository[Data Access Layer]
    Repository --> DB[(PostgreSQL)]
    Service --> Audit[Audit Service]
    Audit --> AuditDB[(Audit Logs)]
```

### Layered Structure
* `controller`: REST Endpoints
* `service`: Core Business Logic & Concurrency Control
* `repository`: JPA Data Access
* `entity`: Database Models
* `dto`: Data Transfer Objects
* `exception`: Global Error Handling

## Concurrency Control

ReserveX implements two types of locking to handle race conditions during reservations:

### 1. Pessimistic Locking
* **Mechanism**: Uses `SELECT ... FOR UPDATE` to lock the resource row at the database level.
* **Trade-off**: Higher consistency, lower throughput in high-contention scenarios as other transactions must wait for the lock to be released.
* **Usage**: `POST /api/reservations?lockMode=pessimistic`

### 2. Optimistic Locking
* **Mechanism**: Uses a `@Version` column on the `Resource` entity. The transaction fails if the version has changed since it was read.
* **Trade-off**: Higher throughput, but transactions might fail and require retries if many users attempt to book the same resource simultaneously.
* **Usage**: `POST /api/reservations?lockMode=optimistic`

## Database Schema (ER Diagram)

```mermaid
erDiagram
    RESOURCE ||--o{ RESERVATION : has
    RESOURCE {
        uuid id PK
        string name
        string type
        string status
        long version
        timestamp created_at
        timestamp updated_at
    }
    RESERVATION {
        uuid id PK
        uuid resource_id FK
        string user_id
        timestamp start_time
        timestamp end_time
        string status
        timestamp created_at
    }
    AUDIT_LOG {
        uuid id PK
        string user_id
        string action
        timestamp timestamp
        text metadata
    }
```

## Getting Started

### Prerequisites
* Docker & Docker Compose

### Run the application
```bash
docker compose up --build
```
The API will be available at `http://localhost:8080`.

## API Documentation

### Resource APIs
* `POST /api/resources`: Create a resource
* `GET /api/resources`: List all resources
* `GET /api/resources/{id}`: Get resource details
* `PUT /api/resources/{id}`: Update resource
* `DELETE /api/resources/{id}`: Delete resource

### Reservation APIs
* `POST /api/reservations?lockMode=pessimistic`: Create reservation
* `GET /api/reservations/resource/{resourceId}`: View by resource
* `GET /api/reservations/user/{userId}`: View by user
* `DELETE /api/reservations/{id}`: Cancel reservation

### Audit APIs
* `GET /api/audit`: View audit history

## AWS Deployment Guide (EC2)

1. **Launch EC2 Instance**: Use Ubuntu 22.04 LTS or Amazon Linux 2023.
2. **Install Docker**:
   ```bash
   sudo apt update && sudo apt install docker.io docker-compose -y
   ```
3. **Clone Repository**:
   ```bash
   git clone <repo-url>
   ```
4. **Environment Setup**: Create a `.env` file with production database credentials.
5. **Run**:
   ```bash
   sudo docker-compose up -d
   ```
6. **Security Groups**: Ensure port 80/8080 is open in AWS Console.

## Testing
Run tests using Maven:
```bash
mvn test
```
