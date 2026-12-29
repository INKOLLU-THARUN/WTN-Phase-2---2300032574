# React Context API

Prop drilling occurs when a value is passed through several components that do not use it.

Context API provides shared data directly to descendant components with:

- `createContext()`
- a Provider
- `useContext()` or a custom hook

## AuthContext

`src/context/AuthContext.jsx` creates `AuthContext`, maintains the demo user and authentication state, and exposes `login()` and `logout()` through `AuthProvider`.

The custom `useAuth()` hook reads the context and throws a useful error when used outside `AuthProvider`.
