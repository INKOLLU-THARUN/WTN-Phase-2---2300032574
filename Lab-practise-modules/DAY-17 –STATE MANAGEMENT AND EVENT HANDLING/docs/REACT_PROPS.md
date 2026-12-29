# React Props

Props are inputs passed from a parent component to a child component. Props are read-only in the child, and React uses new prop values to render the component again.

## Passing values

The parent passes props as JSX attributes:

```jsx
<StudentCard name="Aarav Sharma" year={3} />
```

The child receives them through a functional parameter:

```jsx
function StudentCard({ name, year = 1 }) {
  return <p>{name} - Year {year}</p>
}
```

Props can contain strings, numbers, arrays, objects, and functions. The dashboard passes student objects to `StudentDetails` and individual values to `StudentCard`.

`StudentCard`, `CourseCard`, and `DepartmentCard` demonstrate reusable components and default values.
