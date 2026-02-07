# Clustered FX Deals Data Warehouse

## Overview
This is a specialized Data Warehouse application developed for **Bloomberg** to process and store FX (Foreign Exchange) deals. The system is designed to handle high volumes of deal data with a focus on data integrity, idempotency, and resilience.

## Core Features
- **Batch Import**: Supports processing multiple deals in a single request.
- **Idempotency**: Ensures that a deal with the same Unique ID is never imported twice.
- **Partial Success (No Rollback)**: Adheres to the requirement that valid rows must be persisted even if other rows in the same batch fail.
- **Robust Validation**: Uses JSR-303 Bean Validation to ensure all fields (Currencies, Amounts, Timestamps) meet ISO standards and business rules.
- **Scalable Architecture**: Dockerized setup with PostgreSQL for reliable data persistence.

---

## Technical Stack
- **Java**: 17
- **Framework**: Spring Boot 3.x
- **Database**: PostgreSQL 15
- **Testing**: JUnit 5, Mockito, AssertJ
- **Build Tool**: Maven
- **Containerization**: Docker & Docker Compose

---

## Logic & Implementation
The core logic resides in `FxDealServiceImpl`. It processes a list of deals by iterating through them and attempting to persist each one individually.

- If a deal ID already exists, it is marked as `Skipped: Duplicate`.
- If a database or mapping error occurs for a specific deal, that error is caught and logged, allowing the loop to continue to the next deal (Requirement: **No Rollback allowed**).
- Success and failure statuses are returned in a detailed response map.

---

## Getting Started

### Prerequisites
- Docker & Docker Compose
- Maven (if running locally)
- Make (optional, for automation)

### Running the Application
To build and start the entire stack (Database + API):
```bash
make all
```
Alternatively, use manual commands:
```bash
mvn clean package -DskipTests
docker-compose up --build -d
```

### Accessing the API
The API will be available at: `http://localhost:8080/api/v1/deals`

### Database Access
To inspect the stored deals directly in the container:
```bash
make db-shell
# Then run: SELECT * FROM fx_deals;
```

### Quality Assurance & Testing
The project includes comprehensive Unit Tests covering the business logic in the service layer.

Test Coverage includes:
- **Single Save Success**: Verifies correct mapping and repository interaction.
- **Duplicate Detection**: Ensures existing IDs are skipped.
- **Batch Processing**: Validates multiple successful saves in one call.
- **Mixed Batch Handling**: Demonstrates that the system correctly identifies successes, duplicates, and failures within the same request.
- **Continuity After Failure**: Confirms that one failing deal does not halt the processing of subsequent valid deals.

Run tests using:
```bash
make test
```

### API Usage Example
**POST** `/api/v1/deals`

Payload:
```json
[
    {
        "dealUniqueId": "DEAL001",
        "fromCurrencyCode": "USD",
        "toCurrencyCode": "EUR",
        "timestamp": "2024-02-07T10:30:00",
        "amount": 1000.50
    },
    {
        "dealUniqueId": "DEAL002",
        "fromCurrencyCode": "GBP",
        "toCurrencyCode": "USD",
        "timestamp": "2024-02-07T11:00:00",
        "amount": 2500.00
    },
    {
      "dealUniqueId": "DEAL002",
      "fromCurrencyCode": "GBP",
      "toCurrencyCode": "USD",
      "timestamp": "2024-02-07T11:00:00",
      "amount": 2500.00
    }
]
```

Response Example:
```json
{
    "DEAL001": "Success",
    "DEAL002": "Success",
    "DEAL002": "Skipped: Duplicate"
}
```

Developed by Erray