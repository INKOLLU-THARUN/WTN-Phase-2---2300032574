import { NavLink, useNavigate } from 'react-router-dom'
import { useTheme } from '../context/ThemeContext.jsx'
import { useAuth } from '../context/AuthContext.jsx'

export default function Navbar() {
  const { theme, toggleTheme } = useTheme()
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <header className="navbar">
      <NavLink className="brand" to="/">SMS<span>20</span></NavLink>
      <nav className="nav-links" aria-label="Main navigation">
        <NavLink to="/">Home</NavLink>
        <NavLink to="/dashboard">Dashboard</NavLink>
        <NavLink to="/students">Students</NavLink>
        <NavLink to="/courses">Courses</NavLink>
        <NavLink to="/learning">Learning</NavLink>
        <NavLink to="/about">About</NavLink>
      </nav>
      <div className="nav-actions">
        <button className="icon-button" type="button" onClick={toggleTheme} title="Toggle theme" aria-label="Toggle theme">
          {theme === 'light' ? 'Moon' : 'Sun'}
        </button>
        {user ? (
          <button className="button small" type="button" onClick={handleLogout}>Logout</button>
        ) : (
          <NavLink className="button small" to="/login">Login</NavLink>
        )}
      </div>
    </header>
  )
}
