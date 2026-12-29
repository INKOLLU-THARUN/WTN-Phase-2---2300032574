# React Functional Components

## Functional Components

A functional component is a JavaScript function that returns JSX. It can accept props and manage state.

## Component Composition

The application uses this hierarchy:

```text
App
├── Header
├── Home
│   ├── Welcome
│   └── StudentList
│       └── StudentCard
└── Footer
```

## Props

Props are read-only inputs passed from parent to child:

```jsx
<StudentCard student={student} />
```

`StudentCard` reads the `student` prop and renders its ID, name, email, department, and course.

## Reusability

`StudentCard` is reusable because it receives data instead of containing a fixed student. `StudentList` maps the data array and creates one card for each sample student.
