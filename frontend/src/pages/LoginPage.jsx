import { useState } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import '../auth.css'

export default function LoginPage() {
  const { isAuthenticated, login } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const [error, setError] = useState('')

  if (isAuthenticated) {
    return <Navigate to="/admin" replace />
  }

  function submit(event) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)

    if (!login(form.get('username'), form.get('password'))) {
      setError('Email hoặc mật khẩu không đúng.')
      return
    }

    navigate(location.state?.from?.pathname || '/admin', { replace: true })
  }

  return (
    <main className="wn-login">
      <form className="wn-login-card" onSubmit={submit}>
        <p className="wn-login-brand">WellNest</p>
        <h1>Đăng nhập quản trị</h1>
        <p className="wn-login-copy">Đăng nhập mẫu để quản lý hoạt động phòng khám.</p>

        <label>
          Email
          <input name="username" type="email" autoComplete="username" required />
        </label>
        <label>
          Mật khẩu
          <input name="password" type="password" autoComplete="current-password" required />
        </label>

        {error && <p className="wn-login-error" role="alert">{error}</p>}

        <button type="submit">Đăng nhập</button>
        <p className="wn-login-hint">
          Tài khoản demo: admin@wellnest.local / admin123
        </p>
      </form>
    </main>
  )
}
