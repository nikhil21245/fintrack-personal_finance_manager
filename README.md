# 💰 FinTrack — Personal Finance Manager

> A production-grade **Microservices** backend application built with **Spring Boot**, featuring real-time alerts, automated monthly reports, and a fully containerized deployment using Docker.

---

## 📌 Table of Contents

- [Overview](#-overview)
- [Architecture](#-architecture)
- [Tech Stack](#-tech-stack)
- [Microservices](#-microservices)
- [Features](#-features)
- [API Reference](#-api-reference)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Running Locally](#-running-locally)
- [Environment Variables](#-environment-variables)
- [Kafka Topics](#-kafka-topics)
- [Database Design](#-database-design)
- [Key Design Decisions](#-key-design-decisions)
- [Screenshots](#-screenshots)

---

## 🧾 Overview

FinTrack is a **Personal Finance Manager** built as a microservices system. Users can:

- Record and categorize income and expenses
- Set monthly budgets per category and track utilization
- Create savings goals and track contributions
- Receive real-time alerts when budgets are exceeded or large expenses are detected
- Get automated monthly financial reports exported as PDF

The system is designed following **microservices best practices** — each service is independently deployable, owns its own database, and communicates via REST (Feign) or asynchronous messaging (Kafka).

---

## 🏗️ Architecture

```
Client (Postman / Frontend)
            │
            ▼
    ┌───────────────┐
    │  API Gateway  │  Port 8080  — JWT validation, routing
    └───────┬───────┘
            │
    ┌───────┴────────────────────────────────────────────┐
    │                                                    │
    ▼                ▼              ▼           ▼        ▼
┌────────┐  ┌─────────────┐  ┌────────┐  ┌────────┐  ┌────────┐
│  Auth  │  │ Transaction │  │ Budget │  │ Report │  │ Alert  │
│Service │  │   Service   │  │Service │  │Service │  │Service │
│  8081  │  │    8082     │  │  8083  │  │  8084  │  │  8085  │
└────────┘  └─────────────┘  └────────┘  └────────┘  └────────┘
    │              │               │           │           │
    ▼              ▼               ▼           ▼           ▼
 auth_db    transaction_db    budget_db   report_db    alert_db
                  │
            Kafka Topics
      transaction.created ──────────────────────► Alert Service
      transaction.created ──────────────────────► Report Service
      budget.exceeded     ──────────────────────► Alert Service
      report.generated    ──────────────────────► Alert Service

Supporting Infrastructure:
  ┌──────────────┐   ┌───────────────┐   ┌────────────────┐
  │ Eureka Server│   │ Apache Kafka  │   │     MySQL      │
  │    8761      │   │     9092      │   │  (5 databases) │
  └──────────────┘   └───────────────┘   └────────────────┘
```

### Service Communication

| Type | Used Between | Purpose |
|---|---|---|
| Feign (Sync) | Budget → Transaction | Fetch spending totals for utilization |
| Feign (Sync) | Report → Transaction | Fetch transactions for batch processing |
| Feign (Sync) | Report → Budget | Fetch budget data for reports |
| Feign (Sync) | Alert → Budget | Fetch budget limits |
| Kafka (Async) | Transaction → Alert | Notify on new transaction |
| Kafka (Async) | Transaction → Report | Update running snapshot |
| Kafka (Async) | Budget → Alert | Notify when budget exceeded |
| Kafka (Async) | Report → Alert | Notify when report is ready |

---

## 🛠️ Tech Stack

| Category | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5.1 |
| Service Discovery | Spring Cloud Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Inter-service Communication | OpenFeign |
| Async Messaging | Apache Kafka |
| ORM | Spring Data JPA + Hibernate |
| Database | MySQL 8.0 |
| Batch Processing | Spring Batch |
| PDF Generation | iText 5.5.13 |
| Security | Spring Security + JWT (jjwt 0.11.5) |
| Build Tool | Maven |
| Utilities | Lombok, Bean Validation |

---

## 🧩 Microservices

### 1. 🔐 Auth Service (Port 8081)
Handles all authentication and authorization concerns.
- User registration and login with BCrypt password hashing
- JWT access token generation (24hr expiry)
- Refresh token management (7 day expiry) with revocation support
- Role-based access control (ROLE_USER, ROLE_ADMIN)
- Audit logging for every security event

### 2. 🌐 API Gateway (Port 8080)
Single entry point for all client requests.
- JWT validation via WebClient call to Auth Service
- Injects `X-User-Id`, `X-User-Role`, `X-User-Email` headers into downstream requests
- Route definitions for all 5 business services
- Public endpoint whitelisting (register, login, refresh)

### 3. 💳 Transaction Service (Port 8082)
Core financial data service.
- Record income and expense transactions
- Category management (Food, Rent, Salary, Transport...)
- Tag system for flexible transaction labeling
- Advanced filtering by date range, type, category
- Publishes `transaction.created` Kafka event on every new transaction

### 4. 💰 Budget Service (Port 8083)
Budget and savings management.
- Monthly budget creation with per-category allocation
- Real-time utilization tracking via Feign call to Transaction Service
- Publishes `budget.exceeded` Kafka event when spending crosses limit
- Savings goals with contribution tracking and auto-completion

### 5. 📊 Report Service (Port 8084)
Automated report generation using Spring Batch.
- Spring Batch job runs on 1st of every month (cron: `0 0 1 * *`)
- Chunk-oriented processing: Read → Process → Write in configurable chunk sizes
- Real-time `MonthlySnapshot` updates via Kafka consumer
- PDF export using iText with income/expense summary and category breakdown
- Publishes `report.generated` Kafka event after completion

### 6. 🔔 Alert Service (Port 8085)
Real-time notification and anomaly detection.
- Kafka consumer for all 3 topics: `transaction.created`, `budget.exceeded`, `report.generated`
- User-defined alert rules (LARGE_EXPENSE, BUDGET_EXCEEDED, GOAL_MET, REPORT_READY)
- Threshold-based spending anomaly detection
- Notification preference management (Email, SMS, Push — channel stubs)
- Unread alert tracking and bulk mark-as-read

### 7. 🗂️ Eureka Server (Port 8761)
Service registry and discovery.
- All services register on startup
- Gateway resolves `lb://service-name` to actual host:port
- Dashboard available at `http://localhost:8761`

---

## ✨ Features

- ✅ **JWT Authentication** — Stateless, validated at Gateway level only
- ✅ **Microservices Architecture** — 7 independently deployable services
- ✅ **Event-Driven Design** — Kafka async messaging between services
- ✅ **Service Discovery** — Eureka + load-balanced Feign clients
- ✅ **Spring Batch** — Fault-tolerant chunk processing for monthly reports
- ✅ **PDF Export** — iText-generated financial reports with category breakdown
- ✅ **Real-time Alerts** — Rule-based alerting and anomaly detection
- ✅ **Savings Goals** — Target tracking with auto-completion
- ✅ **Database Isolation** — Separate MySQL database per service
- ✅ **Soft Delete** — Users deactivated not deleted (audit safety)
- ✅ **Global Exception Handling** — Consistent error responses across all services

---

## 📡 API Reference

### Auth Service
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/auth/register` | Register new user | Public |
| POST | `/auth/login` | Login, returns JWT + refresh token | Public |
| POST | `/auth/logout` | Revoke refresh token | Required |
| POST | `/auth/refresh-token` | Get new access token | Public |
| POST | `/auth/validate-token` | Validate JWT (internal) | Public |
| GET | `/auth/users` | Get all users | Required |
| GET | `/auth/users/{id}` | Get user by ID | Required |
| PUT | `/auth/users/{id}` | Update user profile | Required |
| DELETE | `/auth/users/{id}` | Soft delete user | Required |
| PUT | `/auth/users/{id}/change-password` | Change password | Required |
| POST | `/auth/roles` | Create role | Required |
| GET | `/auth/roles` | Get all roles | Required |
| POST | `/auth/users/{id}/assign-role` | Assign role to user | Required |
| GET | `/auth/audit-logs/{userId}` | Get audit log history | Required |
| PUT | `/auth/users/{id}/deactivate` | Deactivate user account | Required |

### Transaction Service
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/transactions` | Add new transaction | Required |
| GET | `/transactions/{id}` | Get transaction by ID | Required |
| GET | `/transactions/user/{userId}` | Get all user transactions | Required |
| PUT | `/transactions/{id}` | Update transaction | Required |
| DELETE | `/transactions/{id}` | Delete transaction | Required |
| GET | `/transactions/user/{userId}/filter` | Filter by date/type/category | Required |
| GET | `/transactions/user/{userId}/summary` | Income vs expense summary | Required |
| GET | `/transactions/user/{userId}/search` | Search by keyword | Required |
| POST | `/transactions/{id}/tags` | Attach tag to transaction | Required |
| POST | `/categories` | Create category | Required |
| GET | `/categories` | Get all categories | Required |
| PUT | `/categories/{id}` | Update category | Required |
| DELETE | `/categories/{id}` | Delete category | Required |
| POST | `/tags` | Create tag | Required |
| GET | `/tags/user/{userId}` | Get user tags | Required |

### Budget Service
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/budgets` | Create monthly budget | Required |
| GET | `/budgets/{id}` | Get budget by ID | Required |
| GET | `/budgets/user/{userId}` | Get all user budgets | Required |
| PUT | `/budgets/{id}` | Update budget | Required |
| DELETE | `/budgets/{id}` | Delete budget | Required |
| GET | `/budgets/{id}/utilization` | Get live spending vs budget | Required |
| GET | `/budgets/user/{userId}/active` | Get current active budget | Required |
| POST | `/budgets/{id}/categories` | Allocate amount to category | Required |
| GET | `/budgets/{id}/categories` | Get category allocations | Required |
| PUT | `/budgets/{id}/categories/{catId}` | Update category allocation | Required |
| POST | `/savings-goals` | Create savings goal | Required |
| GET | `/savings-goals/user/{userId}` | Get all savings goals | Required |
| POST | `/savings-goals/{id}/contribute` | Add contribution | Required |
| GET | `/savings-goals/{id}/progress` | Get progress percentage | Required |
| PUT | `/savings-goals/{id}/status` | Update goal status | Required |

### Report Service
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/reports/generate` | Manually trigger report | Required |
| GET | `/reports/{id}` | Get report by ID | Required |
| GET | `/reports/user/{userId}` | Get all user reports | Required |
| GET | `/reports/user/{userId}/latest` | Get latest report | Required |
| DELETE | `/reports/{id}` | Delete report | Required |
| GET | `/reports/{id}/items` | Get category breakdown | Required |
| GET | `/reports/user/{userId}/snapshot/{month}/{year}` | Get monthly snapshot | Required |
| GET | `/reports/user/{userId}/snapshots` | Get all snapshots | Required |
| GET | `/reports/{id}/export` | Export as PDF | Required |
| GET | `/reports/export-logs/user/{userId}` | Get export history | Required |
| GET | `/reports/batch/status` | Get batch job status | Required |
| POST | `/reports/batch/trigger` | Trigger batch manually | Required |
| GET | `/reports/user/{userId}/trend` | 6-month income/expense trend | Required |
| GET | `/reports/user/{userId}/top-categories` | Top spending categories | Required |
| GET | `/reports/user/{userId}/net-worth-trend` | Net savings over months | Required |

### Alert Service
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/alert-rules` | Create alert rule | Required |
| GET | `/alert-rules/user/{userId}` | Get all alert rules | Required |
| PUT | `/alert-rules/{id}` | Update alert rule | Required |
| DELETE | `/alert-rules/{id}` | Delete alert rule | Required |
| PUT | `/alert-rules/{id}/toggle` | Enable/disable rule | Required |
| GET | `/alerts/user/{userId}` | Get all alerts | Required |
| GET | `/alerts/{id}` | Get alert details | Required |
| PUT | `/alerts/{id}/mark-read` | Mark alert as read | Required |
| PUT | `/alerts/user/{userId}/mark-all-read` | Mark all as read | Required |
| DELETE | `/alerts/{id}` | Delete alert | Required |
| GET | `/alerts/user/{userId}/unread-count` | Get unread count | Required |
| GET | `/notification-preferences/{userId}` | Get preferences | Required |
| PUT | `/notification-preferences/{userId}` | Update preferences | Required |
| GET | `/notification-logs/user/{userId}` | Get notification history | Required |
| GET | `/alerts/anomalies/user/{userId}` | Get spending anomalies | Required |

> **Total: 75 REST APIs across 5 business services**

---

## 📁 Project Structure

```
FinTrack/
│
├── docker-compose.yml              # Spin up entire stack
├── mysql-init/
│   └── init.sql                    # Creates all 5 databases
│
├── eureka-server/
│   ├── Dockerfile
│   └── src/main/
│       ├── java/.../EurekaServerApplication.java
│       └── resources/
│           ├── application.yml
│           └── application-docker.yml
│
├── api-gateway/
│   ├── Dockerfile
│   └── src/main/java/.../
│       ├── filter/JwtAuthenticationFilter.java
│       ├── config/GatewayConfig.java
│       └── config/WebClientConfig.java
│
├── auth-service/
│   ├── Dockerfile
│   └── src/main/java/.../
│       ├── entity/          # User, Role, UserRole, RefreshToken, AuditLog
│       ├── repository/
│       ├── dto/
│       ├── service/         # AuthService, UserService, RoleService...
│       ├── controller/      # AuthController, UserController
│       └── security/        # JwtUtil, SecurityConfig, CustomUserDetailsService
│
├── transaction-service/
│   ├── Dockerfile
│   └── src/main/java/.../
│       ├── entity/          # Transaction, Category, Tag, TransactionCategory, TransactionTag
│       ├── repository/
│       ├── dto/
│       ├── service/
│       ├── controller/
│       └── kafka/producer/  # TransactionEventProducer
│
├── budget-service/
│   ├── Dockerfile
│   └── src/main/java/.../
│       ├── entity/          # Budget, BudgetCategory, BudgetUtilization, SavingsGoal, SavingsContribution
│       ├── repository/
│       ├── dto/
│       ├── service/
│       ├── controller/
│       ├── feign/           # TransactionServiceClient
│       └── kafka/producer/  # BudgetEventProducer
│
├── alert-service/
│   ├── Dockerfile
│   └── src/main/java/.../
│       ├── entity/          # AlertRule, Alert, NotificationPreference, NotificationLog, SpendingAnomaly
│       ├── repository/
│       ├── dto/
│       ├── service/
│       ├── controller/
│       ├── feign/           # BudgetServiceClient
│       ├── kafka/consumer/  # AlertKafkaConsumer
│       └── kafka/event/     # TransactionCreatedEvent, BudgetExceededEvent, ReportGeneratedEvent
│
└── report-service/
    ├── Dockerfile
    └── src/main/java/.../
        ├── entity/          # Report, ReportItem, BatchJobExecution, MonthlySnapshot, ExportLog
        ├── repository/
        ├── dto/
        ├── service/         # ReportService, PdfExportService, SnapshotService
        ├── controller/
        ├── feign/           # TransactionServiceClient, BudgetServiceClient
        ├── kafka/           # TransactionEventConsumer, ReportEventProducer
        └── batch/           # ReportJobConfig, ReportItemReader, ReportItemProcessor, ReportItemWriter
```

---

## 🚀 Getting Started

### Prerequisites

Make sure the following are installed:

| Tool | Version | Download |
|---|---|---|
| Java JDK | 17+ | https://adoptium.net |
| Maven | 3.8+ | https://maven.apache.org |
| Docker Desktop | Latest | https://docker.com/products/docker-desktop |
| Git | Latest | https://git-scm.com |

### Clone the Repository

```bash
git clone https://github.com/your-username/fintrack.git
cd fintrack
```

---



### Step 1 — Build all service JARs

```bash
cd auth-service        && mvn clean package -DskipTests && cd ..
cd api-gateway         && mvn clean package -DskipTests && cd ..
cd eureka-server       && mvn clean package -DskipTests && cd ..
cd transaction-service && mvn clean package -DskipTests && cd ..
cd budget-service      && mvn clean package -DskipTests && cd ..
cd alert-service       && mvn clean package -DskipTests && cd ..
cd report-service      && mvn clean package -DskipTests && cd ..
```

### Step 2 — Start entire stack

```bash
docker-compose up --build
```

### Step 3 — Verify all services are up

```bash
docker ps
```

Expected output — 10 containers running:

```
fintrack-zookeeper
fintrack-kafka
fintrack-mysql
fintrack-eureka
fintrack-gateway
fintrack-auth
fintrack-transaction
fintrack-budget
fintrack-alert
fintrack-report
```

### Step 4 — Access services

| Service | URL |
|---|---|
| Eureka Dashboard | http://localhost:8761 |
| API Gateway | http://localhost:8080 |
| Auth Service | http://localhost:8081 |
| Transaction Service | http://localhost:8082 |
| Budget Service | http://localhost:8083 |
| Report Service | http://localhost:8084 |
| Alert Service | http://localhost:8085 |



---

## 💻 Running Locally

If you prefer running services in IntelliJ without Docker:

### Step 1 — Start infrastructure

```bash
# Start only Kafka + Zookeeper via Docker
docker-compose up zookeeper kafka -d
```

### Step 2 — Setup MySQL locally

```sql
-- Run in MySQL Workbench
CREATE DATABASE fintrack_auth_db;
CREATE DATABASE fintrack_transaction_db;
CREATE DATABASE fintrack_budget_db;
CREATE DATABASE fintrack_report_db;
CREATE DATABASE fintrack_alert_db;
```

### Step 3 — Start services in order

```
1. eureka-server       (8761)
2. auth-service        (8081)
3. api-gateway         (8080)
4. transaction-service (8082)
5. budget-service      (8083)
6. alert-service       (8085)
7. report-service      (8084)
```

### Step 4 — Test registration

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Nikhil",
    "email": "nikhil@fintrack.com",
    "password": "password123"
  }'
```

---

## ⚙️ Environment Variables

All configuration is managed via Spring profiles.



### Key Configuration Values

| Variable | Default (Local) | Docker |
|---|---|---|
| MySQL Host | `localhost:3306` | `mysql:3306` |
| Kafka Host | `localhost:9092` | `kafka:9092` |
| Eureka Host | `localhost:8761` | `eureka-server:8761` |
| JWT Secret | Set in auth application.yml | Same |
| JWT Expiry | 86400000ms (24hr) | Same |
| Refresh Expiry | 604800000ms (7 days) | Same |

---

## 📨 Kafka Topics

| Topic | Producer | Consumers | Trigger |
|---|---|---|---|
| `transaction.created` | Transaction Service | Alert Service, Report Service | Every new transaction |
| `budget.exceeded` | Budget Service | Alert Service | When spending > budget limit |
| `report.generated` | Report Service | Alert Service | After batch job completes |
| `alert.triggered` | Alert Service | — (log only) | Internal alerting |

### Kafka Event Payloads

**transaction.created**
```json
{
  "transactionId": 1,
  "userId": 101,
  "amount": 5500.00,
  "type": "EXPENSE",
  "description": "Grocery shopping",
  "date": "2024-01-15",
  "categoryId": 3
}
```

**budget.exceeded**
```json
{
  "budgetId": 5,
  "userId": 101,
  "budgetName": "January 2024",
  "totalLimit": 30000.00,
  "spentAmount": 31500.00,
  "month": 1,
  "year": 2024
}
```

**report.generated**
```json
{
  "reportId": 12,
  "userId": 101,
  "month": 1,
  "year": 2024,
  "status": "READY"
}
```

---

## 🗄️ Database Design

| Database | Service | Key Tables |
|---|---|---|
| `fintrack_auth_db` | Auth Service | users, roles, user_roles, refresh_tokens, audit_logs |
| `fintrack_transaction_db` | Transaction Service | transactions, categories, tags, transaction_categories, transaction_tags |
| `fintrack_budget_db` | Budget Service | budgets, budget_categories, budget_utilizations, savings_goals, savings_contributions |
| `fintrack_report_db` | Report Service | reports, report_items, monthly_snapshots, batch_job_executions_custom, export_logs |
| `fintrack_alert_db` | Alert Service | alert_rules, alerts, notification_preferences, notification_logs, spending_anomalies |

**Total: 25 tables across 5 databases**

---

## 🎯 Key Design Decisions

### 1. Database Per Service
Each microservice owns its own MySQL database. No service queries another service's database directly. Cross-service data needs are fulfilled via Feign (sync) or Kafka (async).

### 2. JWT Validation at Gateway Only
JWT is validated once at the API Gateway. On success, the Gateway injects `X-User-Id`, `X-User-Role`, and `X-User-Email` headers into the request. Downstream services read these headers directly — no Spring Security dependency needed in business services.

### 3. Kafka for Loose Coupling
Transaction Service has zero knowledge of Alert Service or Report Service. It publishes events to Kafka topics and continues. Consumers process events independently. Adding a new consumer never requires changes to the producer.

### 4. BigDecimal for Financial Data
All monetary amounts use `BigDecimal` with `precision=12, scale=2`. Using `double` or `float` for financial calculations causes floating-point precision errors which are unacceptable in finance applications.

### 5. Spring Batch for Report Generation
Monthly reports use Spring Batch's chunk-oriented processing (chunk size = 10). If a chunk fails, only that chunk rolls back — not the entire job. This ensures fault tolerance for large datasets.

### 6. Kafka Message Key = UserId
All Kafka messages use `userId` as the partition key. This guarantees that all events for the same user go to the same partition, preserving event ordering per user.

### 7. Soft Delete
Users are never hard-deleted from the database. Setting `active = false` preserves audit history and maintains referential integrity with transaction and audit log records.

---

## 🔐 Authentication Flow

```
1. POST /auth/register or /auth/login
        │
        ▼
2. Auth Service validates credentials
        │
        ▼
3. Returns: { accessToken, refreshToken, userId, role }
        │
        ▼
4. Client sends: Authorization: Bearer <accessToken>
        │
        ▼
5. API Gateway intercepts request
        │
        ▼
6. Gateway calls POST /auth/validate-token
        │
        ├── Invalid → 401 Unauthorized (request stops here)
        │
        └── Valid → Gateway injects headers:
                    X-User-Id: 101
                    X-User-Role: ROLE_USER
                    X-User-Email: user@example.com
                          │
                          ▼
                   Downstream Service
                   reads X-User-Id header directly
```

---

## 📊 Spring Batch Flow

```
Cron: 0 0 1 * * (Midnight, 1st of every month)
              │
              ▼
    ReportJobConfig.runMonthlyReportJob()
              │
              ▼
    For each userId:
              │
    ┌─────────▼──────────┐
    │   ReportItemReader  │  ← Feign call to Transaction Service
    │  reads transactions │     loads all user transactions
    └─────────┬──────────┘
              │ one transaction at a time
    ┌─────────▼────────────┐
    │ ReportItemProcessor  │  ← transforms to ReportItem
    │ categorizes INCOME   │     (income/expense split)
    │ vs EXPENSE           │
    └─────────┬────────────┘
              │ chunk of 10 items
    ┌─────────▼──────────┐
    │   ReportItemWriter  │  ← aggregates by category
    │   saves to DB       │     saves to report_items table
    └─────────┬──────────┘
              │
              ▼
    Save MonthlySnapshot
              │
              ▼
    Mark Report as READY
              │
              ▼
    Publish report.generated → Kafka
              │
              ▼
    Alert Service notifies user
```

---

## 🧪 Sample API Calls

### Register and Login

```bash
# Register
POST http://localhost:8080/auth/register
{
  "name": "Nikhil Sharma",
  "email": "nikhil@example.com",
  "password": "secure123"
}

# Login
POST http://localhost:8080/auth/login
{
  "email": "nikhil@example.com",
  "password": "secure123"
}
# Response: { "accessToken": "eyJ...", "refreshToken": "uuid..." }
```

### Add Transaction

```bash
POST http://localhost:8080/transactions
Authorization: Bearer eyJ...
{
  "amount": 5000.00,
  "type": "EXPENSE",
  "description": "Monthly groceries",
  "date": "2024-01-15",
  "categoryId": 3
}
```

### Create Budget

```bash
POST http://localhost:8080/budgets
Authorization: Bearer eyJ...
{
  "name": "January 2024",
  "totalLimit": 30000.00,
  "month": 1,
  "year": 2024
}
```

### Check Budget Utilization

```bash
GET http://localhost:8080/budgets/1/utilization
Authorization: Bearer eyJ...

# Response:
{
  "budgetName": "January 2024",
  "totalLimit": 30000.00,
  "spentAmount": 18500.00,
  "remainingAmount": 11500.00,
  "utilizationPercentage": 61.67,
  "exceeded": false
}
```

### Export Monthly Report as PDF

```bash
GET http://localhost:8080/reports/1/export
Authorization: Bearer eyJ...
# Returns PDF file as binary download
```

---

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/add-recurring-transactions`)
3. Commit your changes (`git commit -m 'Add recurring transaction support'`)
4. Push to the branch (`git push origin feature/add-recurring-transactions`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

**Nikhil Kusale**
- 🎓 B.E. Electronics & Telecommunication — IIIT Pune (2024)
- 💼 Java Backend Developer
- 🔗 LinkedIn: https://www.linkedin.com/in/nikhil-kusale-2567a0200/
- 🐙 GitHub: https://github.com/nikhil21245

---

## ⭐ If you found this project helpful, please give it a star!

---

*Built with ❤️ using Spring Boot Microservices*
