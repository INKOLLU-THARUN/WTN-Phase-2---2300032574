# React Refs and useRef

Refs provide a mutable container that persists across renders. Unlike state, reading or changing `ref.current` does not schedule a component re-render.

## Syntax

```jsx
const inputRef = useRef(null)
inputRef.current?.focus()
```

Use refs for DOM access, keyboard focus, interval IDs, previous values, and mutable values that do not affect rendering. Use state when a value must update the UI.

The practical components demonstrate DOM focus, previous-name tracking, and a mutable counter that updates without re-rendering.
