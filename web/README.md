# OrtakRaf web client

React 19 · TypeScript · Vite · React Router

## Run

```
npm install
npm run dev
```

Opens on http://localhost:5173. The dev server forwards `/api` to the API on http://localhost:8080,
so start the backend first (see `../backend/README.md`).

## Build

```
npm run build
```

## Pages (Sprint 1)

| Path | Page | Story |
|------|------|-------|
| `/register` | Create an account (home-branch dropdown) | US-08 |
| `/login` | Log in for members and employees | US-09, US-10 |
| `/catalogue` | Items of the home branch, category filter, search while typing, paging | US-01, US-02, US-03 |
| `/items/:id` | Item details; "Reserve" disabled when the item is not available | US-04 |
| `/desk` | Branch desk (employees only) | US-10 |

The login token is kept in `localStorage` and sent as `Authorization: Bearer <token>`.
