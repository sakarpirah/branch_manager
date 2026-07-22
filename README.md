# Branch Manager — Backend (Spring Boot)

An educational, multi-role enterprise backend built with **Spring Boot 3**,
**Spring Security + JWT**, and **Spring Data JPA**. It manages a company's
**branches, employees, clients, suppliers, and sales**, with three roles that
each see different data.

This project was written to be **read and understood** — nearly every class has
comments explaining *why* it exists.

---

## 1. The three roles

| Role     | Can do                                                                 |
|----------|------------------------------------------------------------------------|
| ADMIN    | Everything, company-wide. Sets up branches, employees, assigns managers.|
| MANAGER  | Manages **only their own branch** (team, clients, suppliers, sales).    |
| EMPLOYEE | Logs their own sales and sees only their own clients.                   |

Data isolation ("a manager can't see another branch") is enforced in the
**service layer** — this is the *ownership check*, separate from the *role check*
done by Spring Security. Violations return **HTTP 403**.

---

## 2. Architecture (layered MVC)

```
Controller  ->  Service  ->  Repository  ->  Database
   (DTOs in/out)   (business rules,     (Spring Data JPA)
                    role scoping)
```

- **entity/** — JPA classes mapped to tables.
- **repository/** — Spring Data JPA interfaces (+ JPQL aggregations for reports).
- **dto/** — request/response objects (validated, never expose entities).
- **service/** — business logic + role-based data scoping.
- **controller/** — REST endpoints with `@PreAuthorize` role rules.
- **security/** — JWT creation/validation, user loading, current-user helper.
- **config/** — Security + CORS + data seeding.
- **exception/** — custom exceptions + one global JSON error handler.

---

## 3. Database

The **base schema** (`employee`, `branch`, `client`, `works_with`,
`branch_supplier`) comes from `Creating Company Database.txt` and is kept
intact in `src/main/resources/schema.sql`. The only additions are:

1. `AUTO_INCREMENT` on primary keys (so the app can insert new rows).
2. A new `user_credentials` table (1-to-1 with `employee`) for login/passwords.

`data.sql` seeds the sample "Dunder Mifflin"-style data. Login credentials are
created by `config/DataInitializer.java` so passwords are properly BCrypt-hashed.

---

## 4. How to run

### Option A — zero setup (H2 in-memory, default)
No database install needed. From the project folder:

```bash
mvn spring-boot:run
```

- App: <http://localhost:8080>
- H2 console: <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:mem:branchdb`, user `sa`, empty password)

### Option B — local MySQL
Create/allow a `branch_manager` database, then run with the `dev` profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Configure credentials via env vars `DB_USER`, `DB_PASSWORD` (defaults `root`/`root`).

### Option C — Docker
```bash
docker build -t branch-manager-backend .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:mysql://host.docker.internal:3306/branch_manager \
  -e DB_USER=root -e DB_PASSWORD=root \
  -e JWT_SECRET=change-me-please-32-chars-minimum \
  branch-manager-backend
```

---

## 5. Demo logins

All demo users share the password **`password123`**. Log in with the employee id:

| empId | Name           | Role     |
|-------|----------------|----------|
| 100   | David Wallace  | ADMIN    |
| 102   | Michael Scott  | MANAGER (Scranton) |
| 106   | Josh Porter    | MANAGER (Stamford) |
| 105   | Stanley Hudson | EMPLOYEE |
| 108   | Jim Halpert    | EMPLOYEE |

---

## 6. Trying the API (curl)

**1) Log in and copy the token:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"empId":100,"password":"password123"}'
```

**2) Call a protected endpoint with the token:**
```bash
TOKEN=... # paste the token from step 1
curl http://localhost:8080/api/dashboard/admin \
  -H "Authorization: Bearer $TOKEN"
```

---

## 7. Endpoint summary

| Method | Path                                   | Roles              |
|--------|----------------------------------------|--------------------|
| POST   | `/api/auth/login`                      | public             |
| POST   | `/api/auth/register`                   | ADMIN              |
| GET    | `/api/dashboard/admin`                 | ADMIN              |
| GET    | `/api/dashboard/manager`               | MANAGER            |
| GET    | `/api/dashboard/employee`              | EMPLOYEE           |
| GET/POST/PUT/DELETE | `/api/branches[/{id}]`    | ADMIN              |
| POST   | `/api/branches/{id}/assign-manager`    | ADMIN              |
| GET/POST/PUT/DELETE | `/api/employees[/{id}]`   | ADMIN, MANAGER     |
| GET    | `/api/clients[/{id}]`                  | ALL (scoped)       |
| POST/PUT/DELETE | `/api/clients[/{id}]`         | ADMIN, MANAGER     |
| GET/POST | `/api/suppliers`                     | ADMIN, MANAGER     |
| DELETE | `/api/suppliers/{branchId}/{name}`     | ADMIN, MANAGER     |
| GET/POST | `/api/sales`                         | ALL (scoped)       |
| GET    | `/api/reports/sales-by-employee`       | MANAGER            |
| GET    | `/api/reports/sales-by-client`         | MANAGER            |

---

## 8. Security notes for production
- Set a strong `JWT_SECRET` env var (32+ chars).
- Use the `prod` profile (`ddl-auto: validate`, no seed scripts, quiet logs).
- Restrict `CORS_ORIGINS` to your real frontend URL.
- Disable the H2 console.
