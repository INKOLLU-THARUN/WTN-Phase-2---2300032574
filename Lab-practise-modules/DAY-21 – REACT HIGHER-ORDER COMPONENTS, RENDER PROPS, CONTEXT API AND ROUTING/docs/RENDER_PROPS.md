# Render Props

Render Props is a pattern where a component receives a function through a prop and calls that function to decide what UI to render.

```jsx
<MouseTracker render={({ x, y }) => <p>{x}, {y}</p>} />
```

## MouseTracker

`src/components/MouseTracker.jsx` tracks pointer coordinates in local state. It handles mouse movement and touch movement and passes `{ x, y }` to the `render` function.

The About page demonstrates two independent uses:

1. Text that displays coordinates.
2. A visual indicator that follows the pointer.

## Benefits

- Highly flexible UI reuse.
- Clear transfer of state to the caller.
- No wrapper component in React DevTools.

## Limitations

- Many nested render functions can reduce readability.
- Callback identity and memoization need attention in larger applications.
