# React Component Lifecycle

Every component has mount, update, and unmount phases.

| Class lifecycle method | Functional equivalent |
|---|---|
| `constructor()` / initial setup | `useState` and `useRef` |
| `componentDidMount()` | `useEffect(..., [])` |
| `componentDidUpdate()` | `useEffect(..., [dependencies])` |
| `componentWillUnmount()` | Effect cleanup function |

## Mount

The component is created and inserted into the DOM. `useEffect(..., [])` runs after the initial render.

## Update

The component renders after state or prop changes. `useEffect(..., [value])` runs when `value` changes.

## Unmount

The component is removed. Cleanup in `useEffect` stops intervals, removes listeners, and aborts pending work.

`ComponentLifecycle.jsx` displays mount and update messages and demonstrates cleanup when the child is removed.
