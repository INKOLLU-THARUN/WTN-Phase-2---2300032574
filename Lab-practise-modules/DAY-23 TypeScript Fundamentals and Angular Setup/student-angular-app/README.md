# Student Angular App

This Angular 22 standalone application demonstrates routing, components, interpolation, property binding, event binding, and two-way binding with `ngModel`.

## Structure

- `src/main.ts` bootstraps the application.
- `src/index.html` is the browser entry document.
- `src/styles.css` contains global styles.
- `src/app/app.ts` defines the application layout.
- `src/app/app.routes.ts` defines `/home`, `/student`, and wildcard routing.
- `src/app/components/header/` contains professional navigation.
- `src/app/components/footer/` contains footer content.
- `src/app/pages/home/` contains the welcome page.
- `src/app/pages/student/` contains the interactive profile.
- `angular.json` configures Angular builds.
- `package.json` defines scripts and dependencies.

## Run

```powershell
npm install
npm start
```

Open `http://localhost:4200/home` or `http://localhost:4200/student`.

## Build and test

```powershell
npm run build
npm test
```

The student profile uses sample frontend data. `FormsModule` is imported in the standalone `Student` component to enable `[(ngModel)]`.
