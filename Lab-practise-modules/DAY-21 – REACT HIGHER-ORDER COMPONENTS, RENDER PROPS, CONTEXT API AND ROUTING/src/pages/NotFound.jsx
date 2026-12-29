import { Link } from 'react-router-dom'

export default function NotFound() {
  return (
    <main className="not-found">
      <span>404</span>
      <h1>Page not found</h1>
      <p>The route you requested does not exist.</p>
      <Link className="button primary" to="/">Return Home</Link>
    </main>
  )
}
