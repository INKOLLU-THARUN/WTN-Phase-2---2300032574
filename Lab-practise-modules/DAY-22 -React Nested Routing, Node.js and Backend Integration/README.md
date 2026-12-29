# Day 22 - React Nested Routing, Node.js and Backend Integration

This workspace contains a Student Management System built as a React Vite application and a basic Node.js HTTP API.

## Learning objectives

- Configure nested and dynamic React Router routes.
- Create a Node.js HTTP server using built-in modules.
- Demonstrate CommonJS modules, Buffers, streams, and file-system operations.
- Fetch Node.js JSON data in React.
- Create a configurable Spring Boot REST integration and safe demo CRUD mode.

## Folder structure

```text
react-app/
node-server/
  examples/
  data/
  src/
screenshots/
README.md
```

## Technologies

React 19, React Router, Vite, JavaScript, Node.js HTTP module, CommonJS, Fetch API, HTML, and CSS.

## Installation

### React

```powershell
cd react-app
npm install
Copy-Item .env.example .env
npm run dev
```

### Node.js

Open a second terminal:

```powershell
cd node-server
npm install
npm start
```

The Node API listens on `http://localhost:3001` by default. Set `PORT` to change it.

## Environment variables

Copy `react-app/.env.example` to `react-app/.env`:

```env
VITE_NODE_API_URL=http://localhost:3001
VITE_SPRING_API_URL=http://localhost:8080
VITE_USE_MOCK_API=true
```

Set `VITE_USE_MOCK_API=false` only when the configured Spring Boot backend is running. Mock CRUD data is browser-local demo data and is never represented as live MySQL/Spring data.

## API endpoints

Node.js:

- `GET http://localhost:3001/api/students`
- `GET http://localhost:3001/api/students/:id`

Assumed Spring Boot contract:

- `GET /api/students`
- `GET /api/students/{id}`
- `POST /api/students`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}`

The exact Spring Boot URL and endpoint contract were not available in the workspace, so they remain configurable and were not invented as verified endpoints.

## Routing

The application uses `/home`, `/students`, `/students/:id`, `/students/add`, `/students/edit/:id`, and `/about`. The `StudentLayout` route contains nested student pages, while `:id` supplies dynamic student IDs.

## Node.js concepts

- `src/server.js` uses the built-in `http` module and CommonJS.
- `data/students.js` is a custom CommonJS data module.
- `examples/modules-demo.js` demonstrates custom and built-in modules.
- `examples/buffer-stream-demo.js` demonstrates Buffer and stream operations.
- `examples/file-system-demo.js` demonstrates safe create/read/update/delete operations.

## React and Node.js integration

The dashboard and details pages call `VITE_NODE_API_URL/api/students` through `src/api.js`. Loading, API errors, empty lists, and invalid IDs are handled in the UI.

## Spring Boot integration

The app uses a centralized Fetch service for the Spring CRUD contract. It validates forms and shows loading, success, and failure states. When `VITE_USE_MOCK_API=true`, CRUD is performed in `localStorage`; this provides demo mode without falsely claiming a live backend connection.

Set `VITE_USE_MOCK_API=false` after the Spring Boot API is running and adjust `VITE_SPRING_API_URL` and endpoint paths as needed.

## Testing

Node API:

```powershell
cd node-server
npm start
curl http://localhost:3001/api/students
curl http://localhost:3001/api/students/101
curl http://localhost:3001/api/students/999
curl http://localhost:3001/not-a-route
```

Node demonstrations:

```powershell
cd node-server
npm run demo:modules
npm run demo:buffer-stream
npm run demo:file-system
```

React:

```powershell
cd react-app
npm install
npm run lint
npm run build
npm run dev
```

Open `http://localhost:5173`.

## Manual screenshots

Genuine screenshots should be captured inside `screenshots/` after the app and Node server are running. Browser tooling was not available to this implementation session, so no screenshots are claimed.

Suggested pages:

1. `/home`
2. `/students`
3. `/students/101`
4. `/students/add`
5. `/students/edit/101`
6. `/students` after entering a search
7. `http://localhost:3001/api/students`
8. `/students` while the Node.js API is connected

## Common errors

- If React cannot load students, verify Node is running on port `3001` and `VITE_NODE_API_URL` is correct.
- If port `3001` is occupied, set `PORT` before starting Node.
- If Spring operations fail, set `VITE_USE_MOCK_API=false` only after verifying the backend URL and CORS configuration.
- Restart Vite after changing `.env` values.
