import { useState } from 'react'
import { AuthContext } from './context'
import * as authService from '../services/authService'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => authService.getCurrentUser())

  function login(username, password) {
    const loggedIn = authService.login(username, password)
    setUser(loggedIn)
    return loggedIn !== null
  }

  function logout() {
    authService.logout()
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, isAuthenticated: user !== null, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
