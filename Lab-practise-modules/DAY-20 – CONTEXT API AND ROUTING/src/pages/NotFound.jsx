import { Link } from 'react-router-dom'

export default function NotFound() {
  return (
    <div className="page not-found">
      <p className="error-code">404</p>
      <h1>Page Not Found</h1>
      <p>The route you requested does not exist.</p>
      <Link className="button" to="/">Return Home</Link>
    </div>
  )
}
