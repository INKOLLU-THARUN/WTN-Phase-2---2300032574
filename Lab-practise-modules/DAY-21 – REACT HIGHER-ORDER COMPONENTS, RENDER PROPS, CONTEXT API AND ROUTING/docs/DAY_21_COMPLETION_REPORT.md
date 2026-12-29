# Day 21 Completion Report

## Objective

Implement and demonstrate React Higher-Order Components, Render Props, Context API, React Router, and protected routes in a Student Management System.

## Concepts covered

- HOC wrapping and prop preservation
- Render-props mouse tracking
- Component pattern comparison
- Authentication context
- Browser routing and navigation
- Protected route enforcement

## Components created

- `withLogger`
- `StudentList`
- `CourseList`
- `MouseTracker`
- `ProtectedRoute`
- `Navbar`
- `Footer`
- Home, Students, Courses, About, Login, Dashboard, and 404 pages

## Commands

```text
npm install
npm install react-router-dom
npm run lint
npm run build
npm run dev
```

## Testing status

### Commands executed

- `npm install`
- `npm install react-router-dom`
- `npm run lint`
- `npm run build`
- `npm run dev -- --host 127.0.0.1`

### Results

- Production build succeeded.
- Vite transformed 40 modules and produced `dist/index.html`, CSS, and JavaScript bundles.
- Lint completed with three React Fast Refresh warnings:
  - `src/components/StudentList.jsx`
  - `src/components/CourseList.jsx`
  - `src/context/AuthContext.jsx`
- No lint errors were reported.
- The Vite development server started successfully on `http://127.0.0.1:5173/`.
- Browser-page validation and local HTTP verification were denied or timed out by the current sandbox/browser environment.

## Known limitations

- Authentication is frontend-only and resets on refresh.
- Password values are never stored.
- Genuine browser screenshots were not captured. `SCREENSHOTS_NOT_CAPTURED.md` documents the required manual captures.
