# Day 18 Completion Report

## Objective

Complete the React practical covering refs, component lifecycle, `useEffect`, timers, resize events, API fetching, and dashboard integration.

## Concepts implemented

- `useRef` DOM access and mutable values
- Previous-value tracking
- Mount, update, and unmount lifecycle behavior
- Effect dependency arrays and cleanup
- `fetch` with loading, error, retry, and fallback states
- Student registration and reusable components

## Components created

- `Header.jsx`
- `Footer.jsx`
- `FocusInput.jsx`
- `PreviousValue.jsx`
- `MutableReference.jsx`
- `ComponentLifecycle.jsx`
- `BasicEffect.jsx`
- `DocumentTitle.jsx`
- `Timer.jsx`
- `WindowResize.jsx`
- `ApiDataFetching.jsx`
- `Home.jsx`

## Commands

- `npm create vite@latest . -- --template react`
- `npm install`
- `npm run build`
- `npm run lint`
- `npm run dev`

## Verification status

- `npm install`: completed successfully with 25 packages and 0 vulnerabilities.
- `npm run lint`: completed successfully with no warnings.
- `npm run build`: completed successfully; Vite built 29 modules and generated `dist/`.
- `npm run dev -- --host 127.0.0.1`: Vite started successfully at `http://127.0.0.1:5173/`.
- An HTTP smoke request through the sandbox proxy failed with a proxy connection error after the server reported ready. Browser interaction and genuine screenshots were not performed.
