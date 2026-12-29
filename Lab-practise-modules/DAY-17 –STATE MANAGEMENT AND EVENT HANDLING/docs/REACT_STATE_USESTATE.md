# React State and useState

State is data owned and managed by a component. State changes trigger a React render, so the UI reflects the latest value.

```jsx
const [count, setCount] = useState(0)
setCount((current) => current + 1)
```

## State update techniques

- Use functional updates when the next value depends on the previous value.
- Never mutate state arrays or objects directly.
- Create a new array or object for each update.

The counter uses a number state, `StudentStatus` uses a string state, and `StudentList` uses an array of student objects.
