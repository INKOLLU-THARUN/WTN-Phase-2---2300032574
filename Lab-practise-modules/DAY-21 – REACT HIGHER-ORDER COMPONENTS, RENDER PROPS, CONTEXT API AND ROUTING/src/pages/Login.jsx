import { useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [message, setMessage] = useState('')
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const submitLogin = (event) => {
    event.preventDefault()
    if (!username.trim() || !password.trim()) {
      setMessage('Please enter both a username and password.')
      return
    }

    login(username)
    setMessage('Login successful.')
    navigate(location.state?.from || '/student-dashboard', { replace: true })
  }

  return (
    <main className="auth-layout">
      <section className="auth-card">
        <span className="eyebrow">Demonstration login</span>
        <h1>Sign in</h1>
        <p>Use any username and password for this frontend-only learning example.</p>
        <form onSubmit={submitLogin}>
          <label>
            Username
            <input value={username} onChange={(event) => setUsername(event.target.value)} placeholder="Enter your name" />
          </label>
          <label>
            Password
            <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} placeholder="Enter a demo password" />
          </label>
          {message && <p className="form-message">{message}</p>}
          <button className="button primary" type="submit">Login</button>
        </form>
        <p className="security-note">Demo only: no password is stored or securely authenticated.</p>
      </section>
    </main>
  )
}
