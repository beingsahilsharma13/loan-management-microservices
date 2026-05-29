# 🏦 Loan Management System — Microservices

A production-style fintech microservices project built with Java, Spring Boot, Kafka, Redis and PostgreSQL.

## 🏗️ Architecture

```
Client → API Gateway (8080) → [customer-service | loan-service | repayment-service | notification-service]
                                         ↕ Kafka ↕              ↕ Redis ↕             ↕ PostgreSQL ↕
                              Eureka Server (8761) — service discovery
```

## 📦 Services

| Service | Port | Description |
|---|---|---|
| `eureka-server` | 8761 | Service registry — all services register here |
| `api-gateway` | 8080 | Single entry point, routes requests |
| `customer-service` | 8081 | Register & manage customers, Redis cache |
| `loan-service` | 8082 | Apply, approve, reject loans, Kafka producer |
| `repayment-service` | 8083 | Installment schedule, 3 repayment types |
| `notification-service` | 8084 | Kafka consumer, sends alerts |

## 💳 Repayment Types

| Type | How it works |
|---|---|
| **Manual** | `POST /api/repayments/pay/{id}` — Customer pays manually |
| **Auto-Strike** | @Scheduled midnight — overdue installments written off |
| **Auto-Debit** | @Scheduled 9 AM — auto-deducted on due date |

## 🚀 Kafka Topics

| Topic | Producer | Consumer |
|---|---|---|
| `loan-approved` | loan-service | repayment-service, notification-service |
| `repayment-processed` | repayment-service | notification-service |

## ⚡ How to Run

### Step 1 — Start infrastructure
```bash
docker-compose up -d
```
This starts: PostgreSQL, Redis, Kafka, Zookeeper

### Step 2 — Start services (in order)
```bash
# Terminal 1
cd eureka-server && mvn spring-boot:run

# Terminal 2
cd api-gateway && mvn spring-boot:run

# Terminal 3
cd customer-service && mvn spring-boot:run

# Terminal 4
cd loan-service && mvn spring-boot:run

# Terminal 5
cd repayment-service && mvn spring-boot:run

# Terminal 6
cd notification-service && mvn spring-boot:run
```

## 📬 API Endpoints

### Customer Service
```
POST   /api/customers              → Register customer
GET    /api/customers/{id}         → Get customer (Redis cached)
GET    /api/customers              → Get all customers
PUT    /api/customers/{id}         → Update customer
DELETE /api/customers/{id}         → Delete customer
```

### Loan Service
```
POST   /api/loans/apply            → Apply for loan
GET    /api/loans/{id}             → Get loan (Redis cached)
GET    /api/loans/customer/{id}    → Get loans by customer
PUT    /api/loans/{id}/approve     → Approve loan → triggers Kafka event
PUT    /api/loans/{id}/reject      → Reject loan
```

### Repayment Service
```
POST   /api/repayments/pay/{id}?amount=5000    → Manual repayment
POST   /api/repayments/trigger/auto-debit      → Trigger auto-debit manually
POST   /api/repayments/trigger/auto-strike     → Trigger auto-strike manually
GET    /api/repayments/loan/{loanId}           → Get installments by loan
GET    /api/repayments/customer/{customerId}   → Get installments by customer
```

### Notification Service
```
GET    /api/notifications/customer/{id}        → Get all notifications for a customer
```

## 📝 Sample Request: Full Flow

### 1. Register customer
```json
POST /api/customers
{
  "name": "Sahil Sharma",
  "email": "sahil@example.com",
  "phone": "9876543210",
  "address": "Bangalore, India",
  "creditScore": 750
}
```

### 2. Apply for loan
```json
POST /api/loans/apply
{
  "customerId": 1,
  "amount": 100000,
  "tenureMonths": 12,
  "purpose": "Home renovation"
}
```

### 3. Approve loan (triggers Kafka → creates 12 installments automatically)
```
PUT /api/loans/1/approve
```

### 4. Manual repayment
```
POST /api/repayments/pay/1?amount=9168.74
```

## 🛠️ Tech Stack
- **Java 17** + Spring Boot 3.2
- **Spring Cloud** (Eureka, Gateway)
- **Apache Kafka** — event-driven communication
- **Redis** — caching loan and customer data
- **PostgreSQL** — each service has its own database
- **Lombok** — cleaner code
- **Docker Compose** — one command infrastructure setup

## Built with ❤️ by Sahil Sharma
