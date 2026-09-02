# Support Ticket Backend (Spring Boot 3 + Java 21)

## EN: Setup / TR: Kurulum

1. **Requirements / Gereksinimler:** Java 21, Maven 3.9+, PostgreSQL 14+
2. Create the database / Veritabanını oluşturun:
   ```sql
   CREATE DATABASE ticket_system_db;
   ```
3. Update `src/main/resources/application.yml` with your DB credentials and JWT secret.
   `application.yml` dosyasındaki DB bilgilerini ve JWT secret'ını güncelleyin.
4. Run / Çalıştırın:
   ```bash
   mvn spring-boot:run
   ```
5. Swagger UI: http://localhost:8080/swagger-ui.html

## Default seeded account / Varsayılan hesap
On first boot a SUPER_ADMIN is seeded (see `DataSeeder.java`):
- email: `superadmin@ticketsystem.com`
- password: `Admin@123456`

**Change this password immediately in a real deployment.**
**Gerçek bir kurulumda bu şifreyi hemen değiştirin.**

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
