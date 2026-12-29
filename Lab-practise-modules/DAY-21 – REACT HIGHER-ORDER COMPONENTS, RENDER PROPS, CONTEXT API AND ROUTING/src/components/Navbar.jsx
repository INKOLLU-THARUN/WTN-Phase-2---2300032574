import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Navbar() {
  const { isAuthenticated } = useAuth()
  const navigate = useNavigate()

  return (
    <header className="navbar">
      <button className="brand" type="button" onClick={() => navigate('/')}>
        SMS<span>Lab</span>
      </button>
      <nav aria-label="Main navigation">
        <NavLink to="/">Home</NavLink>
        <NavLink to="/students">Students</NavLink>
        <NavLink to="/courses">Courses</NavLink>
        <NavLink to="/about">About</NavLink>
        {isAuthenticated ? (
          <NavLink className="nav-action" to="/student-dashboard">Dashboard</NavLink>
        ) : (
          <NavLink className="nav-action" to="/login">Login</NavLink>
        )}
      </nav>
    </header>
  )
}
