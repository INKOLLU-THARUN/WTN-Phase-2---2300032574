import { createContext, useContext, useMemo, useState } from 'react'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)

  const login = (username) => {
    const cleanName = username.trim()
    setUser({
      name: cleanName,
      role: 'Student Administrator',
      lastLogin: new Date().toLocaleString(),
    })
  }

  const logout = () => setUser(null)
  const value = useMemo(
    () => ({ user, isAuthenticated: Boolean(user), login, logout }),
    [user],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth() must be used inside an AuthProvider')
  }
  return context
}
