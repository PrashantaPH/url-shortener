# URL Shortener — React + Tailwind UI

A small frontend that consumes the Spring Boot URL Shortener API so you can see
the service used end-to-end: create short links, view click stats, open
(redirect) and delete them.

## Stack
- Vite + React 18 + TypeScript
- Tailwind CSS v4

## Prerequisites
- Node.js 18+
- The backend running on `http://localhost:8080` (from `url-shortener-svc/`: `mvn spring-boot:run`)

## Run

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173.

### How it talks to the backend
The Vite dev server proxies `/api/*` to `http://localhost:8080` (see
`vite.config.ts`), so no CORS configuration is needed on the backend during
development. Short links open directly against the backend and follow the 302
redirect.

## Build

```bash
npm run build
npm run preview
```

## Features
- Create a short URL (with optional TTL in days)
- See the generated short link with copy / open actions
- List existing short URLs with click counts, created / expiry dates
- Delete short URLs
- Inline validation mirroring the backend (`http(s)://`, TTL ≥ 0) and
  error toasts from the API's `ProblemDetail` responses
