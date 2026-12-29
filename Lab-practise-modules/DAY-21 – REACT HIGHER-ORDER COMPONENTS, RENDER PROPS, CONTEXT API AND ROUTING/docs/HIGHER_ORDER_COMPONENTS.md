# Higher-Order Components

A Higher-Order Component (HOC) is a function that takes a React component and returns an enhanced component. HOCs reuse behavior without changing the original component.

## Syntax

```jsx
const EnhancedComponent = withLogger(BaseComponent)
```

## withLogger

`src/hoc/withLogger.jsx` accepts any component, renders it with all original props, and logs its render information and props with `console.log()`. The enhanced component receives a meaningful `displayName`.

`StudentList` and `CourseList` are enhanced through their default exports. This preserves normal prop usage while adding logging.

## Benefits

- Reuses common logic.
- Keeps cross-cutting concerns separate from UI components.
- Allows component composition.

## Limitations

- Extra wrapper components make debugging slightly more indirect.
- Static and `ref` forwarding require additional handling.
- Hooks and render props can now express many reuse needs more directly.
