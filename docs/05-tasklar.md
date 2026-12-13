---
aliases:
  - "Task'ler"
tags:
  - ortakraf
  - a2
ozet: "Sprint 1 story'lerinin teknik iş adımları, saat tahmini ve sorumlu"
odev: A2
durum: devam
---

# Tasks

Task, bir story'yi bitirmek için gereken teknik iş adımıdır ve saat cinsinden tahmin edilir. Task'ler sprint planlamasında, yalnızca o sprintin story'leri için çıkarılır. Sonraki sprintlerin task'leri kendi planlama günlerinde yazılacak.

Harita: [[00-harita]] · Story'ler: [[04-user-storyler]] · Sprint: [[07-sprint-planlama]] · Trello: [[10-trello]]

## Yapılacaklar

- [x] Sprint 1 story'leri task'lere bölündü (backend / frontend / veritabanı / test)
- [x] Her task'e saat tahmini ve sorumlu yazıldı
- [x] Task'ler mimariye uygun: Spring Boot REST API + React (TypeScript) + PostgreSQL
- [ ] Gizem onaylayacak
- [ ] Sprint 2 task'leri, Sprint 2 planlamasında (16.12.2026) yazılacak

> [!info] Mimari özeti
> `backend/`: Spring Boot 3, Java 21, Maven, Spring Web, Spring Data JPA, Spring Security (JWT), Flyway, PostgreSQL, JUnit 5 ve Mockito
> `web/`: React, TypeScript, Vite, React Router
> Mobil uygulama ileride aynı REST API'yi kullanacak.

---

## Sprint 1: 09.12 – 15.12.2026 · 17 puan

Sorumlu: **Gizem Gövez** (bütün task'ler). Tür: **BE** backend · **FE** frontend · **DB** veritabanı · **T** test · **OPS** altyapı

### Technical setup (story'ye bağlı değil, puanı yok)

| ID | Task | Type | Hours |
|----|------|------|-------|
| T-00.1 | Create Git repository with `backend/`, `web/`, `docs/` folders, README and .gitignore | OPS | 1 |
| T-00.2 | Generate Spring Boot project with Maven and required dependencies | BE | 2 |
| T-00.3 | Run PostgreSQL with Docker Compose; configure Flyway | DB | 2 |
| T-00.4 | Create React + TypeScript project (Vite), router, layout and API client | FE | 2 |
| T-00.5 | Seed data: Efeler Municipality, 2 branches, 5 categories, 20 items, 2 employees (one per branch) | DB | 1 |
| T-00.6 | GitHub Actions: `mvn test` and `npm run build` on every push | OPS | 1 |
| | | | **9** |

### US-08 Register (3 P)

| ID | Task | Type | Hours |
|----|------|------|-------|
| T-08.1 | `Member` entity, repository and Flyway migration | DB | 1 |
| T-08.2 | `POST /api/auth/register` with validation and BCrypt password hashing | BE | 2 |
| T-08.3 | JUnit tests: successful registration, duplicate e-mail, default trust score 50 | T | 1 |
| T-08.4 | Register page with home-branch dropdown and error messages | FE | 2 |
| | | | **6** |

### US-09 Member login (3 P)

| ID | Task | Type | Hours |
|----|------|------|-------|
| T-09.1 | JWT token service and a security filter that checks the token on every request | BE | 3 |
| T-09.2 | `POST /api/auth/login` returning token and role | BE | 1 |
| T-09.3 | JUnit tests: valid login, wrong password, expired token | T | 1 |
| T-09.4 | Login page, token storage, protected routes, logout | FE | 2 |
| | | | **7** |

### US-10 Employee login (2 P)

| ID | Task | Type | Hours |
|----|------|------|-------|
| T-10.1 | `Employee` entity and roles (`MEMBER`, `EMPLOYEE`); role-based access to `/api/desk/**` | BE | 2 |
| T-10.2 | Tests: employee gets desk access, member gets 403 | T | 1 |
| T-10.3 | Desk menu page (checkout and return placeholders) | FE | 1 |
| | | | **4** |

### US-01 Browse items (3 P)

| ID | Task | Type | Hours |
|----|------|------|-------|
| T-01.1 | `Municipality`, `Branch`, `Category`, `Item` entities and repositories | DB | 2 |
| T-01.2 | `GET /api/items?branchId=&page=` with paging (20 per page) | BE | 2 |
| T-01.3 | Tests: only home-branch items are returned, paging works | T | 1 |
| T-01.4 | Catalogue page: item cards with pagination | FE | 2 |
| | | | **7** |

### US-02 Filter by category (2 P)

| ID | Task | Type | Hours |
|----|------|------|-------|
| T-02.1 | `GET /api/categories` and `categoryId` filter on `/api/items` | BE | 1 |
| T-02.2 | Test: filter returns only items of that category | T | 0.5 |
| T-02.3 | Category dropdown with "clear filter" | FE | 1 |
| | | | **2.5** |

### US-03 Search by name (2 P)

| ID | Task | Type | Hours |
|----|------|------|-------|
| T-03.1 | `q` parameter on `/api/items` (case-insensitive name search) | BE | 1 |
| T-03.2 | Tests: "drill" finds "Bosch Drill"; no match returns empty list | T | 0.5 |
| T-03.3 | Search box that searches while typing, and "No items found" message | FE | 1 |
| | | | **2.5** |

### US-04 View item details (2 P)

| ID | Task | Type | Hours |
|----|------|------|-------|
| T-04.1 | `GET /api/items/{id}` returning the item with its branch and category; 404 if missing | BE | 1 |
| T-04.2 | Tests: details returned; unknown id gives 404 | T | 0.5 |
| T-04.3 | Item details page; "Reserve" button disabled when not available | FE | 1.5 |
| | | | **3** |

### Sprint events

| ID | Task | Hours |
|----|------|-------|
| T-SE.1 | Sprint planning, daily notes, review (demo and screenshots), retrospective | 3 |

---

## Sprint 1 özeti

| Grup | Saat |
|------|------|
| Technical setup | 9 |
| US-08 | 6 |
| US-09 | 7 |
| US-10 | 4 |
| US-01 | 7 |
| US-02 | 2.5 |
| US-03 | 2.5 |
| US-04 | 3 |
| Sprint events | 3 |
| **Toplam** | **44** |

7 günde 44 saat, yani günde ortalama yaklaşık 6,3 saat.

## Kararlar

_Onay bekleniyor._
