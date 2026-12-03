# Multi-Tenant Corporate Support Ticket Management System

EN: Full-stack, multi-tenant (multi-company) SaaS support ticket system.
TR: Çok kiracılı (multi-tenant / multi-company) tam kapsamlı SaaS destek ticket sistemi.

```
support-ticket-system/
├── backend/    Spring Boot 3 + Java 21 + PostgreSQL + JWT + Swagger
├── frontend/   React + Vite + Tailwind CSS (Admin panel, staff & customer portal)
└── mobile/     Flutter (Dart) mobile app for field employees
```

## Quick start / Hızlı başlangıç

1. **Backend** (see `backend/README.md`)
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   **Default Admin Credentials:** Configured via environment variables (see `.env.example`)

2. **Frontend** (see `frontend/README.md`)
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

3. **Mobile** (see `mobile/README.md`)
   ```bash
   cd mobile
   flutter pub get
   flutter create .   # generates native Android/iOS project files
   flutter run
   ```

## Roles / Roller
| Role | Capabilities |
|---|---|
| SUPER_ADMIN | Creates/manages all tenant companies on the platform |
| COMPANY_ADMIN | Manages their company's staff, customers, tickets, and dashboard analytics |
| EMPLOYEE | Claims tickets from the pool, updates status, adds notes |
| CUSTOMER | Opens tickets and tracks their status/responses |

## Multi-tenancy design / Çoklu kiracı tasarımı
- Every `User` and `Ticket` belongs to exactly one `Company`.
- The JWT issued at login embeds `companyId` and `role`.
- Every repository query used by tenant-scoped operations is filtered by `companyId`
  (`TicketRepository`, `UserRepository`), and `TenantContext` centralizes reading the
  current company from Spring Security's context.
- SUPER_ADMIN is the only role not bound to a single company (`companyId` is `null`).

Her `User` ve `Ticket` tam olarak bir `Company`'ye bağlıdır. Login'de üretilen JWT,
`companyId` ve `role` bilgisini taşır. Kiracıya özel operasyonlarda kullanılan her
repository sorgusu `companyId` ile filtrelenir ve `TenantContext`, mevcut firmanın
Spring Security context'inden okunmasını merkezileştirir. SUPER_ADMIN, tek bir firmaya
bağlı olmayan tek roldür (`companyId` değeri `null`'dır).
