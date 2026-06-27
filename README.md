# NYC Traffic Risk Analysis — Backend 

Spring Boot REST API backend for the NYC Traffic Risk Analysis system.
Handles authentication, report management, and ML service integration.

> **Related Repositories:**
> [ML & Data Analysis](https://github.com/cagan-hatun/nyc-traffic-risk-analysis) |
> [Frontend (React PWA)](https://github.com/cagan-hatun/nyc-traffic-frontend)

## Architecture

```
React (PWA)  →  Spring Boot (8080)  →  FastAPI (8000)
                       ↕
                  PostgreSQL
```

Spring Boot acts as the main gateway — handles security, database
operations and proxies ML requests to the FastAPI service.

## Features

- **JWT Authentication** — register, login, 24-hour token expiry
- **Role-based access** — USER and ADMIN roles
- **VGI Report Management** — citizen incident reports with photo upload
- **Admin Panel API** — approve/reject/delete reports, export CSV
- **ML Proxy** — forwards route analysis requests to FastAPI
- **Password Reset** — email-based reset via Gmail SMTP
- **Search History** — stores user route analysis history

## Tech Stack

Java 21 · Spring Boot · Spring Security · JPA/Hibernate ·
PostgreSQL · JWT · BCrypt · Maven

## Setup

### Requirements
- JDK 21+
- PostgreSQL
- Maven

### Installation

```bash
git clone https://github.com/cagan-hatun/nyc-traffic-backend.git
cd nyc-traffic-backend

cp .env.example .env
# Edit .env with your values

./mvnw spring-boot:run
```

### Environment Variables

```
DB_URL=jdbc:postgresql://localhost:5432/traffic_analysis
DB_USERNAME=postgres
DB_PASSWORD=your_password
JWT_SECRET=your_secret_key_min_32_chars
FASTAPI_URL=http://localhost:8000
MAIL_USERNAME=your@gmail.com
MAIL_PASSWORD=your_app_password
FRONTEND_URL=http://localhost:3000
```

## API Endpoints

### Auth
```
POST /api/auth/register
POST /api/auth/login
POST /api/auth/change-password
POST /api/auth/forgot-password
POST /api/auth/reset-password
```

### Reports (VGI)
```
GET  /api/reports/approved     → Public (map markers)
POST /api/reports              → USER (submit report)
GET  /api/reports/my           → USER (own reports)
GET  /api/reports/all          → ADMIN only
PUT  /api/reports/{id}/status  → ADMIN only
DEL  /api/reports/{id}         → ADMIN only
```

### ML & Traffic
```
POST /api/route-risk           → Route analysis (via FastAPI)
GET  /api/grid-stats           → Grid risk scores
GET  /api/forecast/next7       → 7-day Prophet forecast
GET  /api/forecast/next90      → 90-day Prophet forecast
GET  /api/temporal-factors     → Current time multipliers
GET  /api/hourly-risk          → Hourly risk distribution
```

## Project Structure

```
src/main/java/com/trafficanalysis/backend/
├── config/
│   ├── SecurityConfig.java    → JWT filter chain, CORS
│   └── WebConfig.java         → Web MVC config
├── controller/
│   ├── AuthController.java    → Auth endpoints
│   ├── ReportController.java  → VGI report endpoints
│   └── TrafficController.java → ML & traffic endpoints
├── model/
│   ├── User.java
│   ├── Report.java
│   ├── SearchHistory.java
│   └── PasswordResetToken.java
├── repository/                → JPA repositories
├── security/
│   ├── JwtUtil.java           → Token generation & validation
│   └── JwtFilter.java         → Request filter
└── service/
    ├── AuthService.java       → BCrypt + user management
    ├── ReportService.java     → VGI report logic
    ├── FastApiService.java    → ML service proxy
    └── PasswordResetService.java
```