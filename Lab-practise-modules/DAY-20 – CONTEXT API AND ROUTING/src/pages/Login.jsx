import { useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function Login() {
  const [name, setName] = useState('')
  const { login, user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const submit = (event) => {
    event.preventDefault()
    login(name)
    navigate(location.state?.from || '/dashboard', { replace: true })
  }

  return (
    <div className="page narrow-page">
      <p className="eyebrow">Frontend demonstration</p>
      <h1>{user ? `Welcome, ${user.name}` : 'Login'}</h1>
      {user ? (
        <div className="panel">
          <p>You are signed in for this browser session.</p>
          <button className="button danger" type="button" onClick={logout}>Logout</button>
        </div>
      ) : (
        <form className="form-panel" onSubmit={submit}>
          <label>Display name<input value={name} onChange={(event) => setName(event.target.value)} placeholder="Enter a name" required /></label>
          <button className="button" type="submit">Demonstration Login</button>
          <p className="notice">This is not secure authentication. No password or sensitive credential is stored.</p>
        </form>
      )}
    </div>
  )
}
