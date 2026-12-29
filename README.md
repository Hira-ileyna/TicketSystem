<div align="center">

# 🎫 TicketSystem

**Multi-tenant support ticket platform with web and mobile clients**

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![React](https://img.shields.io/badge/React-18-20232A?style=flat-square&logo=react&logoColor=61DAFB)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-3-06B6D4?style=flat-square&logo=tailwindcss&logoColor=white)
![Flutter](https://img.shields.io/badge/Flutter-02569B?style=flat-square&logo=flutter&logoColor=white)

[Features](#features) · [Architecture](#architecture) · [Getting started](#getting-started) · [API](#api) · [Türkçe](#türkçe)

</div>

Several companies share one platform, and each sees only its own users and tickets. Customers open tickets, employees claim and resolve them, and company admins follow the numbers on a dashboard.

## Features

- **Tenant isolation:** ticket and user queries are scoped by company
- **Role-based access:** four roles, secured with JWT and Spring Security
- **Ticket lifecycle:** shared pool, claiming, assignment, notes and an activity log
- **Dashboard:** ticket metrics for company admins
- **Three apps:** REST API, React web panel and a Flutter app for field employees
- **API docs:** Swagger UI out of the box

| Role | What they can do |
|---|---|
| `SUPER_ADMIN` | Create and manage companies |
| `COMPANY_ADMIN` | Manage staff, customers and tickets, view the dashboard |
| `EMPLOYEE` | Claim tickets from the pool, update status, add notes |
| `CUSTOMER` | Open tickets and track their status |

## Architecture

```mermaid
flowchart LR
    Web["React web panel"] -->|"REST + JWT"| API["Spring Boot API"]
    Mobile["Flutter app"] -->|"REST + JWT"| API
    API --> DB[("PostgreSQL")]
```

The JWT carries the user's role and `companyId`. `TenantContext` reads the current company from the security context, and the services pass it to the repository queries.

```
TicketSystem/
├── backend/    Spring Boot REST API
├── frontend/   React + Vite + Tailwind CSS
└── mobile/     Flutter app
```

## Getting started

**Requirements:** Java 21, Maven 3.9+, PostgreSQL 14+, Node.js 18+ and, for mobile, Flutter

### 1. Backend

Create the database:

```sql
CREATE DATABASE ticket_db;
```

```bash
cd backend
cp .env.example .env    # set DB_PASSWORD, JWT_SECRET and ADMIN_PASSWORD
mvn spring-boot:run
```

The API runs at `http://localhost:8081`, with Swagger UI at `/swagger-ui.html`. The first `SUPER_ADMIN` account is created from the values in `.env`.

### 2. Web panel

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Open `http://localhost:5173`.

### 3. Mobile app

The app targets the Android emulator by default. For a simulator or a real device, change `baseUrl` in `lib/utils/api_constants.dart`, then:

```bash
cd mobile
flutter create .        # generates the native project files
flutter pub get
flutter run
```

## API

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/auth/login` | Sign in and get a JWT |
| `POST` | `/api/companies` | Create a company and its first admin |
| `POST` | `/api/users` | Create an employee or customer |
| `POST` | `/api/tickets` | Open a ticket |
| `GET` | `/api/tickets/pool` | List unassigned tickets |
| `POST` | `/api/tickets/{id}/claim` | Claim a ticket |
| `PATCH` | `/api/tickets/{id}/status` | Update ticket status |
| `GET` | `/api/dashboard/metrics` | Dashboard metrics |

More detail: [backend](backend/README.md) · [frontend](frontend/README.md) · [mobile](mobile/README.md)

## Türkçe

TicketSystem, birden fazla şirketin aynı platformu kullandığı bir destek talebi sistemidir. Her şirket yalnızca kendi kullanıcılarını ve taleplerini görür. Müşteriler talep açar, çalışanlar talepleri havuzdan üstlenip çözer, şirket yöneticileri de süreci panelden izler.

Kurulum için yukarıdaki adımları izleyin. Şifreler koda yazılmaz, `backend/.env` dosyasından okunur.
