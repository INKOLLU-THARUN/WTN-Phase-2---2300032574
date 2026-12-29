# Authentication and Protected Routes

## Demonstration authentication

`AuthProvider` stores an in-memory demonstration user. The login form validates username and password fields and then calls `login(username)`. Logout clears the user state and redirects to login.

Any username and non-empty password are accepted for the exercise. This is not a secure authentication system.

## ProtectedRoute

`ProtectedRoute` reads `isAuthenticated` from `useAuth()`. Authenticated users receive the requested child page. Unauthenticated users are redirected to `/login` with `Navigate`.

The originally requested location is stored in navigation state so login can return to it after successful demonstration login.

## Limitations

- Authentication state resets on page refresh.
- Credentials and passwords are not stored or verified by a backend.
- Password values and local state must never be persisted to localStorage or sessionStorage.
