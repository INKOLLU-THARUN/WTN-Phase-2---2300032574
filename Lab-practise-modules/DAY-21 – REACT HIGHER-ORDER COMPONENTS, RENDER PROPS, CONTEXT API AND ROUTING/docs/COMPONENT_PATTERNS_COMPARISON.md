# Normal Components, HOCs, and Render Props

| Area | Normal Component | HOC | Render Props |
|---|---|---|---|
| Definition | A function or class that receives props and returns UI | A function that accepts a component and returns an enhanced component | A component that calls a function prop to return UI |
| Shared functionality | Props and child composition | Component wrapper logic | State or behavior passed to a render callback |
| Reusability | Good for UI and data blocks | Good for cross-cutting behavior | Good for flexible behavior and UI variations |
| Composition | Natural JSX nesting | Wrapper/enhanced component composition | Callback composition |
| Advantages | Simple and explicit | Keeps reusable behavior outside components | Dynamic rendering and direct state sharing |
| Limitations | Logic may be duplicated | Indirection and naming/ref concerns | Nested callbacks can become complex |
| Practical use cases | Cards, lists, pages | Logging, analytics, loading state | Mouse/touch tracking, drag behavior |

## Normal component

```jsx
function StudentCard({ student }) {
  return <h3>{student.name}</h3>
}
```

## HOC

```jsx
const LoggedStudentCard = withLogger(StudentCard)
```

## Render props

```jsx
<MouseTracker render={({ x, y }) => (
  <p>Position: {x}, {y}</p>
)} />
```
