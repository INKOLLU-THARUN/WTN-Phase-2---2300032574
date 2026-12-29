# React Student Management App

## Setup

```bash
npm install
Copy-Item .env.example .env
npm run dev
```

Environment variables:

- `VITE_NODE_API_URL` - Node.js API base URL.
- `VITE_SPRING_API_URL` - Spring Boot API base URL.
- `VITE_USE_MOCK_API` - use demo `localStorage` CRUD when `true`; set `false` for a real Spring backend.

## Scripts

- `npm run dev` - start Vite.
- `npm run build` - create a production build.
- `npm run lint` - run Oxlint.
- `npm run preview` - preview the production build.
