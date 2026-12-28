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

## Pages

| Path | Page | Story |
|------|------|-------|
| `/register` | Create an account (home-branch dropdown) | US-08 |
| `/login` | Log in for members and employees | US-09, US-10 |
| `/catalogue` | Items of the home branch, category filter, search while typing, paging | US-01, US-02, US-03 |
| `/items/:id` | Item details and reservation form; "Reserve" disabled when the item is not available | US-04, US-13 |
| `/reservations` | Own reservations, cancel (members only) | US-14 |
| `/loans` | Active loans with days left, overdue in red (members only) | US-17 |
| `/desk` | Branch desk (employees only) | US-10 |
| `/desk/checkout` | Hand out a reserved item (employees only) | US-15 |
| `/desk/return` | Take an item back (employees only) | US-16 |

The login token is kept in `localStorage` and sent as `Authorization: Bearer <token>`.
