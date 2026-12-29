# Day-24 Angular Directives, Pipes, Components and Lifecycle

## Introduction

This lab demonstrates a complete Angular Student Management System interface for Day-24 practical work. It uses standalone components, modern Angular control flow, traditional structural directives, attribute directives, built-in pipes, parent-child communication, reusable cards, and all eight component lifecycle hooks.

## Learning objectives

- Use `@if`, `@for`, and `@switch`.
- Use `*ngIf`, `*ngFor`, and `*ngSwitch`.
- Use `ngClass` and `ngStyle`.
- Format values with Angular pipes.
- Filter a student list.
- Transfer data with `@Input`.
- Emit events with `@Output` and `EventEmitter`.
- Create reusable student card components.
- Observe Angular component lifecycle hooks.

## Folder structure

```text
src/
  app/
    components/
      child/
      lifecycle-demo/
      parent/
      student-card/
      student-list/
    models/
      student.ts
    app.ts
    app.html
    app.css
  styles.css
screenshots/
```

## Angular version

The project was scaffolded with the Angular CLI available in the workspace and uses standalone Angular components. Run `npx ng version` to print the exact installed Angular version.

## Modern control flow

The modern control-flow section in `app.html` demonstrates:

- `@if` for visible student information and an empty state.
- `@for` with `track student.id` for a stable list.
- `@switch` with separate cases for Active, Inactive, and Graduated.

Example:

```html
@if (students.length > 0) {
  @for (student of students; track student.id) {
    @switch (student.status) {
      @case ('Active') { <span>Active student</span> }
    }
  }
} @else {
  <p>No students available.</p>
}
```

## Structural directives

The traditional directives section demonstrates `*ngIf`, `*ngFor`, and `*ngSwitch`. Standalone components import `CommonModule` because these directives are not automatically available.

## Attribute directives

`ngClass` maps status values to green, red, or blue CSS classes. `ngStyle` changes text color, background color, and font size interactively.

## Built-in pipes

The pipes section demonstrates:

- `UpperCasePipe`: `{{ name | uppercase }}`
- `LowerCasePipe`: `{{ department | lowercase }}`
- `DatePipe`: `{{ admissionDate | date:'mediumDate' }}`
- `CurrencyPipe`: `{{ fee | currency:'INR':'symbol':'1.0-0' }}`
- `DecimalPipe`: `{{ marks | number:'1.1-2' }}`

Standalone components use `CommonModule` to make pipes and directives available.

## Student list and filtering

`StudentListComponent` contains realistic records and reads the selected department with `[(ngModel)]`. `filteredStudents` returns every student for "All Departments" or filters by department immediately. If the result is empty, an empty-state message is shown.

## Parent-child communication

`ParentComponent` owns a student and binds it to `ChildComponent`:

```html
<app-child [student]="student" (studentSelected)="onStudentSelected($event)" />
```

`ChildComponent` receives the data using `@Input` and exposes an `@Output` event:

```ts
@Input({ required: true }) student!: Student;
@Output() studentSelected = new EventEmitter<Student>();
```

Clicking the child button sends the same student object back to the parent.

## Reusable StudentCard

`StudentCardComponent` receives a student with `@Input`, uses `ngClass` and `ngStyle`, and emits its selected student through `@Output`. `@for` passes one student object at a time, so the same card markup is reused for every record.

## Lifecycle hooks

`LifecycleDemoComponent` implements:

1. `ngOnChanges`: observes input object changes.
2. `ngOnInit`: initializes data and a demonstration timer.
3. `ngDoCheck`: runs custom change-detection logging.
4. `ngAfterContentInit`: runs after projected content initializes.
5. `ngAfterContentChecked`: runs after projected content is checked.
6. `ngAfterViewInit`: reads a `ViewChild` element.
7. `ngAfterViewChecked`: confirms view checks.
8. `ngOnDestroy`: clears the timer.

Expected execution order:

```text
ngOnChanges
ngOnInit
ngDoCheck
ngAfterContentInit
ngAfterContentChecked
ngAfterViewInit
ngAfterViewChecked
```

Each hook except repeated-view behavior is logged in the browser console. `ngDoCheck` and `ngAfterViewChecked` run frequently and therefore log repeatedly. Every input update causes `ngOnChanges` and repeated change-detection hooks. Hiding the component causes `ngOnDestroy`.

## Console observation

1. Run `npm start`.
2. Open the application at `http://localhost:4200`.
3. Open browser developer tools and select Console.
4. Filter for `[Lifecycle]`.
5. Click **Update Input**.
6. Click **Hide Lifecycle Component**.

## Installation

```powershell
npm install
```

## Run

```powershell
npm start
```

Open `http://localhost:4200`.

## Build and tests

```powershell
npm run build
npm test -- --watch=false
```

The build verifies TypeScript, templates, standalone imports, and Angular compilation. Test execution depends on the local test environment.

## Expected results

- The modern and traditional directive demonstrations render the sample students.
- Status switches show Active, Inactive, and Graduated styling.
- Department filtering updates immediately.
- All five pipes display formatted values.
- Selecting a reusable card shows the selected student.
- Parent-child communication displays the emitted student.
- Updating lifecycle input changes the name, status, and marks.
- Browser console shows the lifecycle sequence and cleanup.

## Screenshots

The `screenshots/` directory is ready for genuine browser captures. It intentionally contains no fake images. Capture these views manually:

1. Home page
2. Student list
3. Department filtering
4. Attribute directives
5. Pipes
6. Parent-child communication
7. Reusable cards
8. Lifecycle demo
9. Browser console lifecycle logs

## Common errors

- **NG0303: Directive not found**: import `CommonModule` or the required standalone directive.
- **Unknown pipe**: import `CommonModule` in the standalone component.
- **Cannot bind to ngModel**: import `FormsModule`.
- **Track expression error**: use a stable unique field such as `student.id`.
- **Lifecycle state update errors**: avoid assigning component state continuously inside `ngDoCheck` or `ngAfterViewChecked`.

## Final learning outcomes

The completed lab shows how Angular declarative templates, reusable components, service-free parent-child data flow, formatting pipes, filtering, and lifecycle hooks combine into a responsive student management interface.
