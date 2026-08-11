# 💳 DigiBank - Digital Banking System

A production-style digital banking backend built with Java 17 and Spring Boot microservices. The system supports account management, internal money transfers, external Razorpay payments, real-time fraud detection, OTP-based verification, notifications, and distributed transaction management using the SAGA pattern.

## 🏗️ High-Level Architecture

![High-Level Architecture](docs/hld.png)

The system consists of an API Gateway, Account, Transaction, Payment, Fraud Detection, and Notification microservices. Apache Kafka provides event-driven communication, Redis provides rate limiting and fraud/OTP state, and each core business service uses its own MySQL database.

## 🧩 Microservices

| Service | Port | Responsibility | Storage |
|---|---|---|---|
| API Gateway | 8080 | Single entry point, routing and Redis-based rate limiting | Redis |
| Account Service | 8081 | Account creation, balance management, debit, credit, refund and account blocking | MySQL `account_db` |
| Transaction Service | 8082 | SAGA orchestration, transfers, transaction status, OTP verification and compensation | MySQL `transaction_db` |
| Payment Service | 8083 | Razorpay order creation and webhook processing | MySQL `payment_db` |
| Fraud Detection Service | 8084 | Real-time fraud checks using Redis | Redis |
| Notification Service | 8085 | Consumes domain events and generates transaction/fraud/payment alerts | — |

## 🔁 SAGA Transaction Flow

The Transaction Service acts as the SAGA orchestrator/decider.

1. Transaction Service calls Account Service through OpenFeign to deduct the sender's balance.
2. The transaction is saved as `PROCESSING`.
3. `transaction.initiated` is published to Kafka.
4. Fraud Detection Service checks velocity, amount anomaly, and balance percentage.
5. A clean transaction publishes `fraud.check.clean`, after which the receiver is credited and the transaction becomes `COMPLETED`.
6. A suspicious transaction publishes `verification.required`.
7. Transaction Service generates a six-digit OTP, stores it in Redis for 5 minutes, and publishes `transaction.otp.generated`.
8. Correct OTP completes the transfer.
9. Wrong or expired OTP triggers a compensating refund, account blocking, and fraud/refund events.

**Transaction Status Lifecycle**

* `PENDING` → `PROCESSING` → `COMPLETED`
* `PENDING` → `PROCESSING` → `PENDING_VERIFICATION` → `COMPLETED`
* `PENDING` → `PROCESSING` → `PENDING_VERIFICATION` → `FLAGGED`

## 🛡️ Real-Time Fraud Detection

Three fraud patterns are implemented:

| Pattern | Logic | Default Configuration |
|---|---|---|
| Velocity Check | More than N transactions from the same account within 60 seconds | 5 transactions/minute |
| Amount Anomaly Check | Transaction exceeds the configured multiplier of the running average | 5x |
| Balance Percentage Check | Transaction exceeds the configured percentage of current balance | 90% |

Redis is used for fast, stateful fraud counters and temporary values.

## 💸 Razorpay Integration

Payment Service handles external payments through Razorpay.

* `POST /api/v1/payments/create-order`
* `POST /api/v1/payments/webhook`

Webhook events such as `payment.captured` and `payment.failed` are converted into Kafka events consumed by Notification Service.

The project uses Razorpay Test Mode for development. Razorpay credentials must remain in `.env` and must never be committed to GitHub.

## 📨 Kafka Topics

| Topic | Producer | Consumer |
|---|---|---|
| `transaction.initiated` | Transaction Service | Fraud Detection Service |
| `fraud.check.clean` | Fraud Detection Service | Transaction Service |
| `verification.required` | Fraud Detection Service | Transaction Service |
| `transaction.otp.generated` | Transaction Service | Notification Service |
| `transaction.completed` | Transaction Service | Account Service, Notification Service |
| `transaction.refunded` | Transaction Service | Notification Service |
| `fraud.detected` | Transaction Service | Account Service, Notification Service |
| `payment.completed` | Payment Service | Notification Service |
| `payment.failed` | Payment Service | Notification Service |

## 🧱 Tech Stack

* **Language:** Java 17
* **Framework:** Spring Boot, Spring Cloud Gateway
* **Persistence:** Spring Data JPA, MySQL
* **Caching/State:** Spring Data Redis, Redis
* **Messaging:** Apache Kafka, Zookeeper
* **Service communication:** OpenFeign
* **Payments:** Razorpay Java SDK
* **API Documentation:** OpenAPI 3, Swagger UI, springdoc-openapi
* **Infrastructure:** Docker / Docker Compose
* **Other:** Lombok, Spring Boot Actuator, Bean Validation

## 📖 API Documentation

Each core REST service exposes its own Swagger UI and OpenAPI specification.

| Service | Swagger UI | OpenAPI JSON |
|---|---|---|
| Account Service | http://localhost:8081/swagger-ui/index.html | http://localhost:8081/v3/api-docs |
| Transaction Service | http://localhost:8082/swagger-ui/index.html | http://localhost:8082/v3/api-docs |
| Payment Service | http://localhost:8083/swagger-ui/index.html | http://localhost:8083/v3/api-docs |

Swagger documentation is exposed directly by these services. Gateway Swagger aggregation is not configured.

## ⚙️ Getting Started

### Prerequisites

* Java 17+
* Maven
* Docker Desktop
* MySQL
* Git
* Razorpay Test Account for payment testing

### 1. Clone the repository

```bash
git clone https://github.com/thevickykumar/DigiBank.git
cd DigiBank
```

### 2. Start infrastructure

```bash
docker compose up -d
```

Or, when appropriate for the local Docker configuration:

```bash
docker compose up -d redis zookeeper kafka
```

### 3. Configure environment variables

Create a local `.env` file at the project root using `.env.example` as the template.

```text
DigiBank/
├── .env
├── .env.example
├── .gitignore
├── account-service/
├── api-gateway/
├── fraud-detection-service/
├── notification-service/
├── payment-service/
└── transaction-service/
```

The `.env` file contains local credentials and environment-specific configuration and must not be committed.

### 4. Start the services

Recommended ports:

* API Gateway: `8080`
* Account Service: `8081`
* Transaction Service: `8082`
* Payment Service: `8083`
* Fraud Detection Service: `8084`
* Notification Service: `8085`

From an individual service directory:

```bash
.\mvnw.cmd spring-boot:run
```

### 5. Try the system

Create two accounts:

```http
POST /api/v1/accounts
```

Transfer money:

```http
POST /api/v1/transactions/transfer
```

Example:

```json
{
  "senderAccountNumber": "698804611525",
  "receiverAccountNumber": "015322549311",
  "amount": 100,
  "description": "Test transfer"
}
```

To trigger the velocity fraud rule, perform more than 5 transactions from the same account within 60 seconds. In development mode, check Notification Service logs for the OTP.

Verify an OTP with:

```http
POST /api/v1/transactions/{transactionId}/verify?otp={otp}
```

## 🔒 Security and Configuration

Sensitive configuration is externalized from source code, including:

* Database credentials
* Kafka configuration
* Redis configuration
* Razorpay credentials
* Service URLs

**Commit:** `.env.example`

**Do not commit:** `.env`

Before pushing:

```bash
git status
git check-ignore -v .env
```

## 📁 Project Structure

```text
DigiBank/
├── account-service/
├── api-gateway/
├── fraud-detection-service/
├── notification-service/
├── payment-service/
├── transaction-service/
├── docs/
├── .env
├── .env.example
├── .gitignore
├── docker-compose.yml
└── README.md
```

## 🔮 Future Improvements

* Real SMS/email delivery using Twilio or JavaMail
* Distributed tracing across the SAGA workflow
* Kafka Streams for advanced fraud aggregation
* Resilience4j circuit breakers around Feign calls
* Production Razorpay integration
* Hosted HTTPS webhook endpoint
* Authentication and authorization with JWT
* Centralized logging and monitoring
* More comprehensive integration tests

## 👨‍💻 Author

**Vicky Kumar**

GitHub: [https://github.com/thevickykumar](https://github.com/thevickykumar)
