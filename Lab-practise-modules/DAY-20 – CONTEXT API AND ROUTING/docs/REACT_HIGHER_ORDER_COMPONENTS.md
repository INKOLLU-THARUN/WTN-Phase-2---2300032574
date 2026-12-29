# Higher-Order Components

A Higher-Order Component (HOC) is a function that takes a component and returns an enhanced component. HOCs reuse logic such as loading states, authorization checks and page-title updates.

```jsx
const Enhanced = withLoading(StudentList)
```

The loading HOC removes loading concerns from the wrapped component, authentication HOC demonstrates access control, and the page-title HOC updates `document.title` with cleanup.
