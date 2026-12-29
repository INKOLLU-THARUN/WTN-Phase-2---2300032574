# React Router

React Router enables client-side routing in a Single Page Application. It changes the displayed route without performing a full server reload.

The application uses:

- `BrowserRouter` in `main.jsx`
- `Routes` and `Route` in `App.jsx`
- `NavLink` in `Navbar.jsx`
- `useNavigate()` for brand and logout navigation
- `Navigate` inside `ProtectedRoute`

## Routes

| Path | Page |
|---|---|
| `/` | Home |
| `/students` | Student |
| `/courses` | Courses |
| `/about` | About |
| `/login` | Login |
| `/student-dashboard` | Protected dashboard |

Any unmatched route renders the 404 page.
