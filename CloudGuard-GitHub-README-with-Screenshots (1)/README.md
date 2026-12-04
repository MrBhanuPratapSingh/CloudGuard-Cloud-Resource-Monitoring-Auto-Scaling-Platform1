# CloudGuard — Cloud Resource Monitoring & Auto-Scaling Platform

**Monitor. Scale. Save.**

CloudGuard is a cloud resource monitoring and management platform built around a **Java Spring Boot microservices backend** and a **React frontend**. It is designed to provide a centralized experience for cloud resource visibility, user access, monitoring, alerts, cost analysis, reporting, and auto-scaling workflows.

The backend uses an API Gateway as a common entry point, Eureka for service discovery, JWT-based authentication, and separate services for distinct business responsibilities.

> **Screenshot note:** The images in this README are locally stored, AI-generated UI concept mockups created for project documentation. They are not screenshots captured from a running application. They are included as image files in this repository and do not rely on external image links. Replace them with real application screenshots when available.

## Table of Contents

- [Project Overview](#project-overview)
- [Application Screenshots](#application-screenshots)
- [Key Features](#key-features)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Microservices](#microservices)
- [API Reference](#api-reference)
- [Authentication Flow](#authentication-flow)
- [Database Design](#database-design)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation and Setup](#installation-and-setup)
- [Running Locally](#running-locally)
- [Testing with Postman](#testing-with-postman)
- [Security](#security)
- [Future Enhancements](#future-enhancements)
- [Author](#author)

## Project Overview

Cloud infrastructure produces operational data about resource utilization, service health, alerts, and cost. CloudGuard aims to make this information easier to understand through a centralized web application and independently maintainable backend services.

### Objectives

- Provide a unified view of cloud resource information.
- Track CPU, memory, and storage metrics.
- Provide a foundation for threshold-based alerts.
- Organize resource usage and cost information.
- Support policy-driven auto-scaling workflows.
- Secure APIs using JWT authentication.
- Separate backend responsibilities into microservices.

## Application Screenshots

All images below are stored in `docs/images/` in this repository. GitHub renders these local image files directly.

### Login Page

The login screen represents the entry point for registered users. Auth Service validates credentials and issues a JWT for protected requests.

![CloudGuard Login Page](docs/images/login.png)

### Main Dashboard

The dashboard concept presents resource counts, active alerts, uptime, and resource utilization trends.

![CloudGuard Dashboard](docs/images/dashboard.png)

### User Profile

The profile screen represents account information. User Service provides profile retrieval and update APIs.

![CloudGuard User Profile](docs/images/profile.png)

### Alerts

The alerts screen illustrates how threshold events, such as high CPU utilization or storage usage, can be presented with severity and context.

![CloudGuard Alerts](docs/images/alerts.png)

### Cost Reports

The cost reports screen illustrates a monthly cost summary and usage trends. It represents the intended Cost and Report service experience.

![CloudGuard Cost Reports](docs/images/cost-reports.png)

### User Management

The user management screen illustrates a possible administrative view of users, roles, and account status.

![CloudGuard User Management](docs/images/user-management.png)

### Architecture Overview

![CloudGuard Microservices Architecture](docs/images/architecture.png)

## Key Features

### Authentication and User Management
- User registration and login.
- Password hashing with BCrypt.
- JWT generation and validation.
- Forgot-password and reset-password workflow.
- Authenticated password-change workflow.
- User profile retrieval and update.

### Cloud Resource Management
- Platform design for CPU, memory, and storage monitoring.
- Resource utilization overview.
- Foundation for threshold-based alerting.
- Cost and usage analysis domain.
- Reporting domain.
- Foundation for policy-based auto-scaling.

### Microservices Infrastructure
- Independent Spring Boot services.
- API Gateway for centralized routing.
- Eureka service discovery.
- Separate databases for authentication and profile data.

## Architecture

CloudGuard follows a microservices architecture. The React frontend is intended to communicate with backend services through the API Gateway. Eureka provides service registration and discovery for configured services.

```mermaid
flowchart TB
    USER[User] --> FRONTEND[React Frontend]
    FRONTEND --> GATEWAY[API Gateway :8080]
    GATEWAY --> AUTH[Auth Service :8081]
    GATEWAY --> PROFILE[User Service :8082]
    GATEWAY --> MONITOR[Monitoring Service]
    GATEWAY --> ALERT[Alert Service]
    GATEWAY --> COST[Cost Service]
    GATEWAY --> REPORT[Report Service]
    AUTH --> AUTHDB[(auth_service_db)]
    PROFILE --> USERDB[(user_service_db)]
    MONITOR --> MONDB[(Monitoring Data)]
    ALERT --> ALERTDB[(Alert Data)]
    COST --> COSTDB[(Cost Data)]
    REPORT --> REPORTDB[(Report Data)]
    EUREKA[Discovery Server :8761]
    AUTH -. registers .-> EUREKA
    PROFILE -. registers .-> EUREKA
    GATEWAY -. discovers .-> EUREKA
    MONITOR -. registers .-> EUREKA
    ALERT -. registers .-> EUREKA
    COST -. registers .-> EUREKA
    REPORT -. registers .-> EUREKA
```

### Request Flow

1. The user interacts with the React frontend.
2. The frontend sends an API request to the API Gateway.
3. The Gateway routes the request to the appropriate backend service.
4. Protected endpoints validate the JWT.
5. The service performs its operation and accesses its own data store.
6. The response returns to the frontend through the Gateway.

### Architecture Principles

- **Separation of concerns:** Each service has a defined responsibility.
- **Service discovery:** Eureka provides a registry for participating services.
- **Centralized routing:** The API Gateway is the common backend entry point.
- **Data ownership:** Services own their data rather than sharing database tables directly.
- **Stateless authentication:** JWTs authenticate protected requests.
- **Independent development:** Services can be built and maintained separately.

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot |
| Microservices | Spring Cloud |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Security | Spring Security |
| Authentication | JWT |
| Password Hashing | BCrypt |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL 8 |
| Frontend | React |
| API Testing | Postman |
| Build Tool | Maven |
| Version Control | Git, GitHub |

## Microservices

| Service | Local Port | Responsibility |
|---|---:|---|
| Discovery Server | `8761` | Eureka service registry |
| API Gateway | `8080` | Routes client requests |
| Auth Service | `8081` | Registration, login, JWT, password workflows |
| User Service | `8082` | Profile operations and password-change coordination |
| Monitoring Service | To be configured | Resource metrics and monitoring domain |
| Alert Service | To be configured | Threshold events and alert management |
| Cost Service | To be configured | Resource usage and cost analysis |
| Report Service | To be configured | Operational and cost summaries |

### Auth Service
- Registers user accounts.
- Hashes passwords using BCrypt.
- Authenticates login requests.
- Issues JWTs with identity and role claims.
- Supports forgot-password and reset-password operations.
- Supports authenticated password changes.

### User Service
- Validates JWTs for protected profile APIs.
- Retrieves the profile associated with the authenticated email.
- Updates profile information.
- Coordinates password changes with Auth Service.

### Domain Services
- **Monitoring:** CPU, memory, storage, and utilization metrics.
- **Alert:** Threshold evaluation, severity, and alert lifecycle.
- **Cost:** Resource usage and cost analysis.
- **Report:** Aggregated monitoring and cost reports.

The API routes and ports for these domain services should be added here as their implementations are configured.

## API Reference

The following endpoints are part of the documented local Auth Service and User Service configuration.

### Auth Service

Base URL: `http://localhost:8081`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `POST` | `/api/auth/register` | Register a user | Public |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT | Public |
| `POST` | `/api/auth/forgot-password` | Request password reset | Public |
| `POST` | `/api/auth/reset-password` | Reset password using a valid token | Public |
| `PUT` | `/api/auth/change-password` | Change password | Bearer token |

### User Service

Base URL: `http://localhost:8082`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/api/users/profile` | Retrieve authenticated user's profile | Bearer token |
| `PUT` | `/api/users/profile` | Update authenticated user's profile | Bearer token |
| `PUT` | `/api/users/change-password` | Coordinate password change with Auth Service | Bearer token |

### Example: Registration

```http
POST http://localhost:8081/api/auth/register
Content-Type: application/json
```

```json
{
  "name": "Test User",
  "email": "testuser@example.com",
  "password": "ChangeMe123!",
  "role": "USER"
}
```

### Example: Login

```http
POST http://localhost:8081/api/auth/login
Content-Type: application/json
```

```json
{
  "email": "testuser@example.com",
  "password": "ChangeMe123!"
}
```

For protected endpoints, send the token returned by login:

```http
Authorization: Bearer <JWT_TOKEN>
```

Use disposable test credentials. Never publish real passwords, access tokens, or password hashes.

## Authentication Flow

```mermaid
sequenceDiagram
    actor User
    participant UI as React Frontend
    participant Gateway as API Gateway
    participant Auth as Auth Service
    participant DB as Auth Database
    User->>UI: Enter email and password
    UI->>Gateway: POST /api/auth/login
    Gateway->>Auth: Route login request
    Auth->>DB: Find user by email
    DB-->>Auth: User record and password hash
    Auth->>Auth: Verify password using BCrypt
    Auth-->>Gateway: JWT and user details
    Gateway-->>UI: Login response
    UI-->>User: Authenticated experience
```

For protected profile requests, the frontend sends the JWT in the Authorization header. User Service validates the token and uses the authenticated identity to locate the profile.

## Database Design

CloudGuard separates authentication data from profile data.

| Database | Owner | Purpose |
|---|---|---|
| `auth_service_db` | Auth Service | Credentials, password hashes, roles, reset-token data |
| `user_service_db` | User Service | User profile information |

This keeps credentials under Auth Service ownership and profile information under User Service ownership. Services should communicate through APIs rather than directly accessing another service's tables.

Additional services can own their own databases as their domain functionality is implemented.

## Project Structure

```text
CloudGuard/
├── backend/
│   ├── discovery-server/
│   ├── api-gateway/
│   ├── auth-service/
│   ├── user-service/
│   ├── monitoring-service/
│   ├── alert-service/
│   ├── cost-service/
│   └── report-service/
├── frontend/
│   └── cloudguard-frontend/
├── docs/
│   └── images/
│       ├── cloudguard-overview.png
│       ├── login.png
│       ├── dashboard.png
│       ├── profile.png
│       ├── alerts.png
│       ├── cost-reports.png
│       ├── user-management.png
│       └── architecture.png
├── docker-compose.yml
├── README.md
└── .gitignore
```

## Prerequisites

- JDK 17
- Maven
- MySQL 8
- Node.js and npm
- Git
- Postman (recommended)

## Installation and Setup

### 1. Clone the repository

```bash
git clone https://github.com/MrBhanuPratapSingh/CloudGuard-Cloud-Resource-Monitoring-Auto-Scaling-Platform1.git
cd CloudGuard-Cloud-Resource-Monitoring-Auto-Scaling-Platform1
```

### 2. Create MySQL databases

Run the following SQL:

```sql
CREATE DATABASE auth_service_db;
CREATE DATABASE user_service_db;
```

### 3. Configure database connections

Set datasource values in each service's `application.properties` or environment-specific configuration.

Example for Auth Service:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/auth_service_db
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

Configure User Service to use `user_service_db`.

### 4. Configure JWT

Auth Service and User Service must use compatible JWT signing and validation settings. Supply the signing secret through an environment variable or secure local configuration. Do not commit secrets to GitHub.

### 5. Build backend services

From each backend service directory:

```bash
mvn clean install
```

If Maven Wrapper is included, Windows users can run:

```bash
mvnw.cmd clean install
```

## Running Locally

Start the locally configured backend components in this order:

1. Discovery Server
2. Auth Service
3. User Service
4. API Gateway

Local addresses:

| Component | URL |
|---|---|
| Eureka Dashboard | `http://localhost:8761` |
| API Gateway | `http://localhost:8080` |
| Auth Service | `http://localhost:8081` |
| User Service | `http://localhost:8082` |

### Run the React frontend

Open a terminal in:

```text
frontend/cloudguard-frontend/
```

Run:

```bash
npm install
npm run dev
```

Open the development URL printed in the terminal. Configure the frontend API base URL to use the API Gateway.

Start additional domain services when their application code and configuration are available in your checkout. These instructions do not assume every domain service is already runnable.

## Testing with Postman

1. Register a test user through Auth Service.
2. Log in with the registered credentials.
3. Copy the JWT returned by login.
4. Call `GET /api/users/profile` with the Bearer token.
5. Update profile information using `PUT /api/users/profile`.
6. Test password changes using `PUT /api/users/change-password`.
7. Test forgot-password and reset-password using a valid reset token.

Example protected-request header:

```http
Authorization: Bearer <JWT_TOKEN>
```

Never share real JWTs, passwords, password hashes, or database credentials.

## Security

- Store passwords as BCrypt hashes, never as plain text.
- Protect private endpoints with JWT authentication.
- Keep database credentials and JWT signing secrets outside source control.
- Use environment variables or a secrets manager for sensitive configuration.
- Do not log complete Authorization headers or JWT values.
- Use HTTPS and secure secret management in deployed environments.
- Validate incoming request data and return safe API errors.

## Future Enhancements

- Integrate cloud-provider APIs for infrastructure metrics.
- Add scheduled or streaming metric collection.
- Implement configurable alert rules and notification channels.
- Add historical utilization charts and cost breakdowns.
- Implement policy-based auto-scaling with safeguards.
- Add unit, integration, and end-to-end tests.
- Add container orchestration and CI/CD pipelines.
- Add centralized logging, metrics, and distributed tracing.
- Deploy the platform to a cloud environment.

## Author

**Bhanu Pratap Singh**

- GitHub: [MrBhanuPratapSingh](https://github.com/MrBhanuPratapSingh)
- LinkedIn: [Bhanu Pratap Singh](https://www.linkedin.com/in/bhanu-pratap-singh-6a4b05293/)

CloudGuard is a portfolio project focused on Java backend engineering, Spring Boot microservices, API security, service discovery, database separation, and cloud resource management concepts.

## Contributing

Suggestions and constructive feedback are welcome. For significant changes, open an issue describing the proposal before submitting a pull request.

## License

No license is specified in this repository. Add a `LICENSE` file if you want to grant explicit open-source reuse permissions.
