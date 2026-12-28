# OrtakRaf API (backend)

Java 21 · Spring Boot 4.2 · Spring Security (JWT) · Spring Data JPA · Flyway · PostgreSQL 17 · JUnit 5

## One-time setup

1. Install PostgreSQL 17 (Windows service, port 5432). On Turkish Windows use the ASCII locale name
   `tr-TR`; the default name "Turkish_Türkiye.1254" makes `initdb` fail.
2. Create the database role and the database (as the `postgres` superuser):

   ```sql
   CREATE ROLE ortakraf LOGIN PASSWORD '<choose a password>';
   CREATE DATABASE ortakraf OWNER ortakraf ENCODING 'UTF8'
          LC_COLLATE 'tr-TR' LC_CTYPE 'tr-TR' TEMPLATE template0;
   ```

3. Put the local secrets into `../.env.local` (project root). The file is ignored by Git.

   ```properties
   ORTAKRAF_DB_PASSWORD=<the password from step 2>
   ORTAKRAF_JWT_SECRET=<Base64 of at least 32 random bytes>
   ORTAKRAF_SEED_EMPLOYEE_PASSWORD=<test password for the seeded employee accounts>
   ```

## Run

```
mvnw.cmd spring-boot:run
```

The API starts on http://localhost:8080. On the first start Flyway creates the tables
(`V1__sprint1_schema.sql`) and loads the sample catalogue (`V2__seed_catalogue.sql`: Efeler Municipality,
2 branches, 5 categories, 20 items). `DevDataSeeder` adds one employee per branch:
`mehmet@ortakraf.local` (Zafer Mahallesi Muhtarlığı) and `zeynep@ortakraf.local` (Efeler Kültür Merkezi),
both with the password from `ORTAKRAF_SEED_EMPLOYEE_PASSWORD`. `DemoLoanSeeder` adds `demo.member@ortakraf.local`
(same password) with a loan that is three days overdue, to show the overdue view of "My loans".

## Test

```
mvnw.cmd test
```

The tests use an in-memory H2 database in PostgreSQL mode and need no running PostgreSQL.

## API (Sprint 1)

| Method | Path | Access | Story |
|--------|------|--------|-------|
| GET | `/api/branches` | public | US-08 (home-branch dropdown) |
| POST | `/api/auth/register` | public | US-08 |
| POST | `/api/auth/login` | public | US-09, US-10 |
| GET | `/api/me` | logged in | – |
| GET | `/api/items?branchId=&categoryId=&q=&page=` | logged in | US-01, US-02, US-03 |
| GET | `/api/items/{id}` | logged in | US-04 |
| GET | `/api/categories` | logged in | US-02 |
| GET | `/api/desk/menu` | EMPLOYEE only (members get 403) | US-10 |
| POST | `/api/reservations` | MEMBER only | US-13 |
| GET | `/api/reservations` | MEMBER only | US-14 |
| POST | `/api/reservations/{id}/cancel` | MEMBER only, own reservation | US-14 |
| GET | `/api/desk/reservations` | EMPLOYEE only, own branch | US-15 |
| POST | `/api/desk/checkouts` | EMPLOYEE only, own branch | US-15 |
| GET | `/api/desk/loans` | EMPLOYEE only, own branch | US-16 |
| POST | `/api/desk/loans/{id}/return` | EMPLOYEE only, own branch | US-16 |
| GET | `/api/loans` | MEMBER only | US-17 |

After login, send the token with every request: `Authorization: Bearer <token>`.
