# Student Management System - Day 25 Final Project

## Project overview

This Angular application implements a professional Student Management System with routing, dependency injection, Spring Boot REST integration, template-driven and reactive forms, Angular Material, CRUD operations, search, filtering, sorting and pagination.

The application is complete in demonstration mode. Live Spring Boot/MySQL operations require a running compatible backend and are not claimed unless verified.

## Folder structure

```text
DAY-25.../
├── student-angular-app/
├── screenshots/
├── api-documentation/
├── README.md
└── .gitignore
```

## Technologies

- Angular 22 standalone application
- TypeScript
- Angular Router
- Angular HttpClient
- Reactive Forms and FormsModule
- Angular Material 22
- RxJS
- Vitest unit tests

## Installation and run

Requirements: Node.js 20 or newer and npm.

```bash
cd student-angular-app
npm install
npm start
```

Open `http://localhost:4200`.

## Angular Material

Angular Material is installed and configured with a Material 3 Azure/blue theme. The application uses MatToolbar, MatSidenav, MatTable, MatPaginator, MatSort, MatFormField, MatInput, MatButton, MatDialog, MatCard, MatSelect and MatProgressSpinner.

## Service and dependency injection

`StudentService` centralizes all student operations:

- `getStudents()`
- `getStudentById(id)`
- `addStudent(student)`
- `updateStudent(id, student)`
- `deleteStudent(id)`

The service is registered through `providedIn: 'root'`, and components receive it through constructor or `inject()` dependency injection. HttpClient is provided with `provideHttpClient()`.

## Routing

- `/home` - dashboard
- `/students` - student table
- `/students/:id` - dynamic student details
- `/add-student` - template-driven registration
- `/edit-student/:id` - reactive update form
- `/reactive-form` - reactive form demonstration
- `/about` - project information
- Unknown paths - 404 page

## API integration

The API base URL is configured in `src/app/app.config.ts` using an `API_BASE_URL` injection token:

```text
http://localhost:8080
```

The API contract is:

```text
GET    /api/students
GET    /api/students/{id}
POST   /api/students
PUT    /api/students/{id}
DELETE /api/students/{id}
```

Set `DEMO_MODE` to `false` in `app.config.ts` to use the Spring Boot API. Set it to `true` to use clearly labeled browser local-storage demonstration data.

The Spring Boot backend and MySQL database were not available for verification in this workspace. No live database operations are claimed.

## Forms

`/add-student` demonstrates template-driven forms using `ngForm`, `ngModel`, required, email, pattern and range validation.

`/reactive-form` demonstrates `FormBuilder`, `FormGroup`, `FormControl` and validators for required, minimum length, email, phone pattern, minimum year and maximum year.

`/edit-student/:id` loads existing data and submits validated updates.

## CRUD, search and filtering

The student list supports text search across ID, name, email, department and course. Department and status information are displayed, sorting and pagination are provided, and deletion requires confirmation through MatDialog.

## Build and tests

```bash
npm run build
npm test -- --watch=false
```

The HTTP service test uses Angular HttpClient testing utilities. The build and unit test commands are the local verification performed for this project.

## Screenshots

Capture pages manually with a browser or VS Code browser tool. The [screenshots instructions](screenshots/README.md) list the required views. Genuine screenshots may be placed in `screenshots/`; no fake screenshots are included.

## API documentation

See [student API documentation](api-documentation/student-api-documentation.md).

## GitHub submission

The project excludes `node_modules`, Angular build output and environment artifacts through `.gitignore`. No remote repository was created and no code was pushed.
