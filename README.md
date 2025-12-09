  # Order & Inventory Microservices -- Assignment

This repository contains **two Spring Boot microservices**:

1.  **Inventory Service** -- Manages product batches, expiry, and stock.
2.  **Order Service** -- Accepts orders and contacts Inventory Service
    to update stock and uses **Circuit Breaker (Resilience4J)** to
    handle inventory-service failures gracefully.

Both services communicate via REST APIs and use H2 in-memory databases.

------------------------------------------------------------------------

## 🚀 Tech Stack

-   Java 17\
-   Spring Boot 3.x\
-   Spring Data JPA\
-   H2 In-Memory Database\
-   RestTemplate / WebClient\
-   Resilience4J Circuit Breaker\
-   Maven\
-   Lombok (optional)

------------------------------------------------------------------------

# 📦 Inventory Service (Port 8081)

Base URL: `/api/v1.0/inventory`

------------------------------------------------------------------------

## 1️⃣ GET `/inventory/{productId}`

Returns inventory batches sorted by expiry date.

### Response Example

``` json
[
  {
    "id": 1,
    "productId": "P100",
    "quantity": 50,
    "expiryDate": "2026-01-01"
  }
]
```

------------------------------------------------------------------------

## 2️⃣ POST `/inventory/update`

Updates inventory after an order is placed.

Example :

{ "productId": "cipla-sdcw-332", "quantity": 5 }

------------------------------------------------------------------------

## 3️⃣ POST `/inventory/add`

Adds a batch manually (useful for testing).

Example:

    /inventory/add?productId=P100&qty=50&expiry=2026-01-01

------------------------------------------------------------------------

# 🛒 Order Service (Port 8082)

Base URL: `/api/v1.0/order`

------------------------------------------------------------------------

## 1️⃣ POST `/order`

### Request

``` json
{
  "productId": "P100",
  "quantity": 3,
}
```

### Success Response

``` json
{
    "id": 3,
    "productId": "cipla-sdcw-332",
    "quantity": 5,
    "status": "CONFIRMED",
    "orderDate": "2025-12-09T21:13:11.858917"
}
```

### Circuit Breaker Fallback Response

``` json
{
  "error": "Inventory service is temporarily unavailable"
}
```

------------------------------------------------------------------------

# ▶️ How to Run Both Services

### 1. Clone repository

``` bash
git clone https://github.com/<your-username>/order-inventory-microservices-assignment.git
```

### 2. Run Inventory Service

``` bash
cd inventory-service
mvn spring-boot:run
```

### 3. Run Order Service

``` bash
cd order-service
mvn spring-boot:run
```

------------------------------------------------------------------------

# 🧪 Testing

### Unit Tests

-   JUnit 5 + Mockito\
-   Inventory batch logic\
-   Order processing logic


------------------------------------------------------------------------

# 🛠 Design Patterns Used

### ✔ Factory Pattern

Used in Inventory Service to pick correct inventory handler.

### ✔ Strategy Pattern

Each handler implements stock-update strategy.

### ✔ Circuit Breaker Pattern (Resilience4J)

Used in Order Service to stabilize communication with Inventory Service.



