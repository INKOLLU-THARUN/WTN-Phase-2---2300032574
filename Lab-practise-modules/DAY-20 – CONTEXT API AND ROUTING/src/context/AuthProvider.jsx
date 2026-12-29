import { useState } from 'react'
import { AuthContext } from './AuthContext.jsx'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)

  const login = (name) => {
    const displayName = name.trim() || 'Student'
    setUser({ name: displayName, role: 'Demonstration user' })
  }

  const logout = () => setUser(null)

  return (
    <AuthContext.Provider value={{ user, isAuthenticated: Boolean(user), login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
