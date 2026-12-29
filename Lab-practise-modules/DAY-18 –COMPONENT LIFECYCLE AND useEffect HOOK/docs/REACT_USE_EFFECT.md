# React useEffect

`useEffect` runs side effects after React renders.

```jsx
useEffect(() => {
  // setup
  return () => {
    // cleanup
  }
}, [dependencies])
```

## Dependency behavior

- No dependency array: runs after every render.
- `[]`: runs once after the initial mount.
- `[count]`: runs when `count` changes.

## Practical examples

- Updating `document.title`
- Starting and clearing an interval
- Registering and removing a resize listener
- Fetching API data and aborting stale requests

## Common mistakes

- Changing state during an effect without a dependency guard can create loops.
- Omitting a dependency can use stale values.
- Forgetting cleanup can cause memory leaks or duplicate listeners.
