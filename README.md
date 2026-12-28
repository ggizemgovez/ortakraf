# OrtakRaf – A Library of Things for Turkish Neighbourhoods

OrtakRaf is a web platform on which neighbours borrow objects such as drills, tents and ladders from municipal branches instead of buying them.

Term project for CSE305 Software Engineering, Aydın Adnan Menderes University.

## Features

**Members**
- Create an account and choose a home branch
- Browse the catalogue, filter it by category and search by name
- Reserve an item for a date range; dates that are already reserved are refused
- See and cancel reservations
- See active loans with the days left; overdue loans are shown in red

**Branch employees**
- Hand out a reserved item with a condition report
- Take an item back with a second condition report

Planned next: item and branch management, identity check, deposits and late fees, followed by an assistant agent that sends reminders and recommends items.

## Technology

| Part | Built with |
|------|------------|
| API | Java 21, Spring Boot 4.2, Spring Security (JWT), Spring Data JPA, Flyway |
| Database | PostgreSQL 17 |
| Web client | React 19, TypeScript, Vite |
| Tests | JUnit 5, in-memory H2 database |

## Getting started

Requirements: JDK 21, Node.js LTS and PostgreSQL 17 on `localhost:5432`.

1. Create the database and the local settings file as described in [backend/README.md](backend/README.md).
2. Start the API on port 8080:

   ```
   cd backend
   mvnw.cmd spring-boot:run
   ```

3. Start the web client in a second terminal, then open http://localhost:5173:

   ```
   cd web
   npm install
   npm run dev
   ```

On macOS and Linux use `./mvnw` instead of `mvnw.cmd`.

## Tests

```
cd backend
mvnw.cmd test
```

62 tests, all passing at the end of Sprint 2 ([recorded output](docs/testing/backend-test-run.txt)). They do not need PostgreSQL.

## Design

![Class diagram of the domain layer](docs/diagrams/class/design-class-diagram-1-domain.png)

- [Class diagram of the application layer](docs/diagrams/class/design-class-diagram-2-application.png)
- [System sequence diagrams](docs/diagrams/sequence), one for each user story

## Project structure

```
backend/            REST API and tests
web/                Web client
docs/
  diagrams/         Class diagrams and system sequence diagrams
  sprint-2/         Burndown chart
  testing/          Recorded test run
```

## Process

The project is developed with Scrum in one-week sprints. Sprint 1 delivered registration, login and the catalogue; Sprint 2 delivered reservations, checkout, return and loans.
