# Introduction to React.js

React.js is a JavaScript library developed by Meta for building reusable, interactive user interfaces. It is commonly used to create component-based single-page applications.

## Why React?

React helps developers describe what the interface should look like for a given state. React's reusable component model makes applications easier to organize, maintain, and test.

## Features

- Component-based architecture
- Declarative UI
- Virtual DOM
- Unidirectional data flow
- JSX syntax
- React Hooks for state and lifecycle behavior

## Components, Props, and State

- **Component:** a reusable function or class that returns UI.
- **Props:** read-only values passed from a parent component to a child.
- **State:** data managed inside a component that can change over time.

```jsx
function Greeting({ name }) {
  const [active, setActive] = useState(true)

  return <button onClick={() => setActive(!active)}>{name}</button>
}
```

## Virtual DOM

The Virtual DOM is an in-memory representation of the page. When state changes, React calculates the differences and updates only the required browser DOM nodes.

## React and Traditional DOM Manipulation

Traditional JavaScript often manually selects DOM elements and modifies them. React instead updates component state and lets React render the corresponding UI. This reduces manual DOM operations and keeps UI behavior predictable.

## React Applications and SPAs

A React single-page application (SPA) loads one HTML document and updates the interface dynamically. It does not need to reload the entire page for ordinary navigation or data updates.
