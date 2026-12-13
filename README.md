# OrtakRaf – A Library of Things for Turkish Neighbourhoods

CSE305 Software Engineering term project (Aydın Adnan Menderes University). OrtakRaf is a web platform that lets neighbours borrow objects (drills, tents, sewing machines…) from municipal branches instead of buying them. An AI Assistant Agent recommends items and reminds members about returns.

## Repository layout

| Folder | Content |
|--------|---------|
| `backend/` | REST API – Java 21, Spring Boot 3, Maven, PostgreSQL, Flyway, JUnit 5 |
| `web/` | Web client – React, TypeScript, Vite |
| `docs/` | Planning notes (Obsidian vault) |
| `assigment1/`, `assignment2/`, `assignment3/` | Course reports and assignment briefs |
| `tools/` | Scripts that build the reports |

## Process

Agile (Scrum), one-week sprints, tracked on Trello. See `assignment2/OrtakRaf_A2_Agile_Planning_v1.0.pdf` for the themes, epics, user stories, product backlog and sprint plan.

## Running locally

Requirements: JDK 21, Node.js LTS, PostgreSQL 17 running on `localhost:5432`.

1. Create the database (once): see `backend/README.md`.
2. Start the API: `cd backend` then `mvnw.cmd spring-boot:run` (port 8080).
3. Start the web client: `cd web` then `npm install` and `npm run dev` (port 5173).
