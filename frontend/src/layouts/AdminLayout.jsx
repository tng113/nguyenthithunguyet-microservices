import { useEffect, useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { errorMessage, isCancel } from '../services/api'
import { notificationService } from '../services/clinicServices'
import '../wellnest.css'

const navigation = [
  ['/admin', '▦', 'Tổng quan'],
  ['/admin/appointments', '▣', 'Lịch hẹn'],
  ['/admin/patients', '♥', 'Bệnh nhân'],
  ['/admin/medical-records', '✚', 'Hồ sơ khám'],
  ['/admin/invoices', '₫', 'Hóa đơn & Doanh thu'],
  ['/admin/clinic-services', '◈', 'Dịch vụ khám'],
  ['/admin/employees', '♙', 'Nhân viên'],
  ['/admin/employee-schedules', '◷', 'Lịch trực bác sĩ'],
]

function userInitials(fullName) {
  if (!fullName) return 'WN'
  const parts = fullName.trim().split(/\s+/)
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase()
  return (parts[parts.length - 2][0] + parts[parts.length - 1][0]).toUpperCase()
}

export default function AdminLayout() {
  const { user, logout } = useAuth()
  const [query, setQuery] = useState('')
  const [panel, setPanel] = useState(null)
  const [compact, setCompact] = useState(false)
  const [notifications, setNotifications] = useState(null)
  const [notifError, setNotifError] = useState('')
  const matches = navigation.filter(([, , title]) => title.toLowerCase().includes(query.trim().toLowerCase()))

  useEffect(() => {
    if (panel !== 'alerts') return
    const controller = new AbortController()
    notificationService.getRecent({ signal: controller.signal })
      .then(data => {
        setNotifError('')
        setNotifications(data)
      })
      .catch(error => {
        if (!isCancel(error)) {
          setNotifError(errorMessage(error, 'Không tải được thông báo từ Appointment Service.'))
        }
      })
    return () => controller.abort()
  }, [panel])

  function toggle(name) {
    setPanel(current => (current === name ? null : name))
  }

  async function markAllRead() {
    try {
      await notificationService.markAllRead()
      setNotifications(current => (current ?? []).map(item => ({ ...item, read: true })))
    } catch (error) {
      setNotifError(errorMessage(error, 'Không đánh dấu đã đọc được.'))
    }
  }

  const displayName = user?.fullName ?? 'Quản trị viên'
  const displayRole = user?.role ?? 'Admin'

  return (
    <div className={'wn-shell' + (compact ? ' wn-compact' : '')}>
      <aside className="wn-side">
        <Link className="wn-brand" to="/admin"><span>W</span><div>WellNest<small>Phòng khám đa khoa</small></div></Link>
        <nav aria-label="Quản trị">
          {navigation.map(([to, icon, title]) => (
            <NavLink key={to} to={to} end onClick={() => setPanel(null)}>
              <span aria-hidden="true">{icon}</span>{title}
            </NavLink>
          ))}
        </nav>
        <Link className="wn-back" to="/">↗ Trang đặt lịch</Link>
      </aside>
      <div className="wn-workspace">
        <header className="wn-top">
          <div className="wn-search">
            <input aria-label="Tìm trang" value={query} onChange={event => setQuery(event.target.value)} placeholder="Tìm trang…" />
            {query.trim() && (
              <div className="wn-pop wn-results">
                {matches.length
                  ? matches.map(([to, , title]) => <Link to={to} key={to} onClick={() => setQuery('')}>{title}</Link>)
                  : <p>Không tìm thấy trang phù hợp</p>}
              </div>
            )}
          </div>
          <div className="wn-tools">
            <button type="button" onClick={() => toggle('settings')} aria-label="Cài đặt">⚙</button>
            <button type="button" className="wn-bell" onClick={() => toggle('alerts')} aria-label="Thông báo">🔔</button>
            <button type="button" className="wn-profile" onClick={() => toggle('profile')}>
              <span>{userInitials(displayName)}</span> {displayName}
            </button>
          </div>
          {panel && (
            <div className="wn-pop wn-panel">
              <button type="button" className="wn-close" onClick={() => setPanel(null)} aria-label="Đóng bảng">×</button>
              {panel === 'settings' && (
                <label>
                  <input type="checkbox" checked={compact} onChange={event => setCompact(event.target.checked)} /> Thu gọn khoảng cách
                </label>
              )}
              {panel === 'profile' && (
                <>
                  <strong>{displayName}</strong>
                  <p>Vai trò: {displayRole} (Mock Auth)</p>
                  {user?.username && <p className="wn-muted">{user.username}</p>}
                  <button type="button" onClick={logout}>Đăng xuất</button>
                </>
              )}
              {panel === 'alerts' && (
                <>
                  <strong>Thông báo phòng khám</strong>
                  {notifError && <p role="alert">{notifError}</p>}
                  {!notifError && notifications === null && <p>Đang tải thông báo…</p>}
                  {notifications?.length === 0 && <p className="wn-muted">Chưa có thông báo.</p>}
                  {notifications?.length > 0 && (
                    <>
                      <button type="button" onClick={markAllRead}>Đánh dấu tất cả đã đọc</button>
                      <ul className="wn-list">
                        {notifications.slice(0, 8).map(item => (
                          <li key={item.id}>
                            <div>
                              <strong>{item.title}</strong>
                              <small>{item.message}</small>
                            </div>
                          </li>
                        ))}
                      </ul>
                    </>
                  )}
                </>
              )}
            </div>
          )}
        </header>
        <main className="wn-main"><Outlet /></main>
      </div>
    </div>
  )
}
