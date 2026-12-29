# Controlled and Uncontrolled Components

## Controlled

React owns the current value through state. The input receives `value` and reports changes through `onChange`.

Benefits include immediate validation, predictable reset behavior, and synchronized display.

## Uncontrolled

The DOM owns the value. A component can read it with `useRef()` or a form `FormData` object.

Use uncontrolled inputs for small opt-in scenarios or integrations with legacy code. Prefer controlled inputs for this dashboard because validation, editing, reset, search, and synchronization all need React state.
