# React Environment Setup

## Requirements

- Node.js 18 or newer
- npm
- Visual Studio Code
- A modern browser

This laboratory used:

- Node.js: `v26.12.1`
- npm: `11.20.0`
- Vite: `8.4.6`
- React: `19.3.1`

## Create and Start the Project

```bash
npm create vite@latest . -- --template react
npm install
npm run dev
```

Open the URL printed by Vite, commonly `http://localhost:5173`.

## Build for Production

```bash
npm run build
npm run preview
```

## Common Errors

- **`npm` is not recognized:** Reinstall Node.js and ensure npm is added to `PATH`.
- **Package installation fails:** Remove `node_modules` and `package-lock.json`, then run `npm install`.
- **Port is occupied:** Start Vite with `npm run dev -- --port 5174`.
- **Blank page:** Check browser console errors and verify imports and component names.
