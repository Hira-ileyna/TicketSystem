# Support Ticket Backend (Spring Boot 3 + Java 21)

## EN: Setup / TR: Kurulum

1. **Requirements / Gereksinimler:** Java 21, Maven 3.9+, PostgreSQL 14+
2. Create the database / Veritabanını oluşturun:
   ```sql
   CREATE DATABASE ticket_db;
   ```
3. Copy `.env.example` to `.env` and set `DB_PASSWORD`, `JWT_SECRET` and `ADMIN_PASSWORD`.
   `.env.example` dosyasını `.env` olarak kopyalayıp bu üç değeri doldurun.
4. Run / Çalıştırın:
   ```bash
   mvn spring-boot:run
   ```
5. Swagger UI: http://localhost:8081/swagger-ui.html

## First admin account / İlk yönetici hesabı
On first boot a SUPER_ADMIN is created from `ADMIN_EMAIL` and `ADMIN_PASSWORD`.
If `ADMIN_PASSWORD` is empty, no account is created.

İlk açılışta `ADMIN_EMAIL` ve `ADMIN_PASSWORD` değerleriyle bir SUPER_ADMIN oluşturulur.
`ADMIN_PASSWORD` boşsa hesap oluşturulmaz.

## API flow / API akışı
1. `POST /api/auth/login` → get JWT
2. SUPER_ADMIN → `POST /api/companies` (creates tenant + first COMPANY_ADMIN)
3. COMPANY_ADMIN → `POST /api/users` (creates EMPLOYEE / CUSTOMER)
4. CUSTOMER → `POST /api/tickets`
5. EMPLOYEE → `GET /api/tickets/pool`, `POST /api/tickets/{id}/claim`, `PATCH /api/tickets/{id}/status`
6. COMPANY_ADMIN → `GET /api/dashboard/metrics`

## Multi-tenancy note / Çoklu kiracı notu
Tenant isolation is enforced at TWO levels:
- **JWT**: every token embeds `companyId`.
- **Repository queries**: every ticket/user query is scoped `...ByCompanyId(...)`, and
  `TenantContext` centralizes reading the current company from the SecurityContext.

Kiracı izolasyonu İKİ seviyede sağlanır:
- **JWT**: her token `companyId` bilgisini taşır.
- **Repository sorguları**: her ticket/user sorgusu `...ByCompanyId(...)` ile sınırlıdır ve
  `TenantContext`, mevcut firmanın SecurityContext'ten okunmasını merkezileştirir.
