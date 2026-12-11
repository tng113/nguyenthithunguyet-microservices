import { useState } from 'react'
import { AuthContext } from './context'
const SESSION_KEY = 'wellnest-admin-authenticated'

export function AuthProvider({ children }) {
  const [isAuthenticated, setIsAuthenticated] = useState(
    () => sessionStorage.getItem(SESSION_KEY) === 'true',
  )

  function login(username, password) {
    const valid = username.trim().toLowerCase() === 'admin@wellnest.local'
      && password === 'admin123'

    if (valid) {
      sessionStorage.setItem(SESSION_KEY, 'true')
      setIsAuthenticated(true)
    }

    return valid
  }

  function logout() {
    sessionStorage.removeItem(SESSION_KEY)
    setIsAuthenticated(false)
  }

  return (
    <AuthContext.Provider value={{ isAuthenticated, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
