# Day 19 - React Forms and Form Validation

A complete React/Vite student management practical with controlled forms, JavaScript validation, reusable components, dynamic CRUD behavior, filtering, and localStorage persistence.

## Setup

```powershell
npm install
npm run dev
```

Open the URL printed by Vite, usually `http://localhost:5173`.

## Build

```powershell
npm run build
npm run preview
```

## Structure

- `src/components` - reusable form and student management components
- `src/pages` - dashboard and validation playground
- `src/utils/formValidation.js` - JavaScript validation rules
- `src/hooks/useStudentStorage.js` - browser persistence hook
- `docs` - beginner-friendly project documentation

## Data Storage

Student records are saved under the `day19-students` localStorage key. Password fields are never persisted.
