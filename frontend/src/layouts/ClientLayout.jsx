import { Link, Outlet } from 'react-router-dom'

export default function ClientLayout() {
  return (
    <>
      <nav aria-label="Trang bệnh nhân" style={{ display: 'flex', gap: '1rem', padding: '0.75rem 1.25rem', borderBottom: '1px solid #e5e7eb' }}>
        <Link to="/">Đặt lịch khám</Link>
        <Link to="/admin">Quản trị WellNest</Link>
      </nav>
      <Outlet />
    </>
  )
}
