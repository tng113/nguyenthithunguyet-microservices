import axios from 'axios'
import { useEffect, useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router-dom'
import { useAuth } from './auth/useAuth'
import './wellnest.css'

const navigation = [
  ['/admin', '▦', 'Tổng quan'],
  ['/admin/appointments', '▣', 'Lịch hẹn'],
  ['/admin/employees', '♙', 'Nhân viên'],
  ['/admin/employee-schedules', '◷', 'Lịch trực bác sĩ'],
]
const employeeApi = axios.create({ baseURL: import.meta.env.VITE_EMPLOYEE_API_URL })
const appointmentApi = axios.create({ baseURL: import.meta.env.VITE_APPOINTMENT_API_URL })

const statusLabels = {
  PENDING: 'Chờ xác nhận',
  CONFIRMED: 'Đã xác nhận',
  CANCELLED: 'Đã hủy',
  COMPLETED: 'Đã khám',
}

function dateKey(date) {
  return [date.getFullYear(), date.getMonth() + 1, date.getDate()]
    .map(part => String(part).padStart(2, '0'))
    .join('-')
}

export function AdminLayout() {
  const { logout } = useAuth()
  const [query, setQuery] = useState('')
  const [panel, setPanel] = useState(null)
  const [compact, setCompact] = useState(false)
  const matches = navigation.filter(([, , title]) => title.toLowerCase().includes(query.trim().toLowerCase()))

  function toggle(name) {
    setPanel(current => current === name ? null : name)
  }

  return (
    <div className={'wn-shell' + (compact ? ' wn-compact' : '')}>
      <aside className="wn-side">
        <Link className="wn-brand" to="/admin"><span>W</span><div>WellNest<small>Phòng khám đa khoa</small></div></Link>
        <nav aria-label="Quản trị">
          {navigation.map(([to, icon, title]) => (
            <NavLink key={to} to={to} end onClick={() => setPanel(null)}><span aria-hidden="true">{icon}</span>{title}</NavLink>
          ))}
          <button type="button" onClick={() => toggle("messages")}><span aria-hidden="true">✉</span>Tin nhắn</button>
        </nav>
        <Link className="wn-back" to="/">↗ Trang đặt lịch</Link>
      </aside>
      <div className="wn-workspace">
        <header className="wn-top">
          <div className="wn-search">
            <input aria-label="Tìm trang" value={query} onChange={event => setQuery(event.target.value)} placeholder="Tìm trang…" />
            {query.trim() && <div className="wn-pop wn-results">
              {matches.length ? matches.map(([to, , title]) => <Link to={to} key={to} onClick={() => setQuery('')}>{title}</Link>) : <p>Không tìm thấy trang phù hợp</p>}
            </div>}
          </div>
          <div className="wn-tools">
            <button onClick={() => toggle('settings')} aria-label="Cài đặt">⚙</button>
            <button className="wn-bell" onClick={() => toggle("alerts")} aria-label="Thông báo">🔔</button>
            <button className="wn-profile" onClick={() => toggle('profile')}><span>TN</span> Thu Nguyệt</button>
          </div>
          {panel && <div className="wn-pop wn-panel">
            <button className="wn-close" onClick={() => setPanel(null)} aria-label="Đóng bảng">×</button>
            {panel === 'settings' && <label><input type="checkbox" checked={compact} onChange={event => setCompact(event.target.checked)} /> Thu gọn khoảng cách</label>}
            {panel === 'profile' && <><strong>Quản trị viên mẫu</strong><p>Phiên đăng nhập demo</p><button type="button" onClick={logout}>Đăng xuất</button></>}
            {panel === 'messages' && <><strong>Tin nhắn</strong><p>Chưa kết nối nguồn dữ liệu tin nhắn.</p></>}
            {panel === 'alerts' && <><strong>Thông báo</strong><p>Chưa kết nối nguồn dữ liệu thông báo.</p></>}
          </div>}
        </header>
        <main className="wn-main"><Outlet /></main>
      </div>
    </div>
  )
}

function Calendar({ date, setDate, entries, staff }) {
  const today = new Date()
  const [month, setMonth] = useState(() => new Date(date.getFullYear(), date.getMonth(), 1))
  const year = month.getFullYear()
  const monthNumber = month.getMonth()
  const count = new Date(year, monthNumber + 1, 0).getDate()
  const offset = (month.getDay() + 6) % 7
  const selected = String(date.toDateString())

  return <aside className="wn-agenda">
    <section className="wn-card">
      <div className="wn-card-title"><h2>{month.toLocaleDateString('vi-VN', { month: 'long', year: 'numeric' })}</h2>
        <div><button aria-label="Tháng trước" onClick={() => setMonth(new Date(year, monthNumber - 1, 1))}>‹</button>
          <button aria-label="Tháng sau" onClick={() => setMonth(new Date(year, monthNumber + 1, 1))}>›</button></div>
      </div>
      <div className="wn-calendar">
        {['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'].map((day, index) => <small key={index}>{day}</small>)}
        {Array.from({ length: offset }, (_, index) => <span key={'blank' + index} />)}
        {Array.from({ length: count }, (_, index) => {
          const day = new Date(year, monthNumber, index + 1)
          return <button key={index} aria-label={day.toLocaleDateString('vi-VN', { dateStyle: 'full' })} aria-pressed={selected === day.toDateString()} aria-current={today.toDateString() === day.toDateString() ? 'date' : undefined} onClick={() => setDate(day)}>{index + 1}</button>
        })}
      </div>
    </section>
    <section className="wn-card">
      <h2>Lịch trong ngày</h2><p className="wn-muted">{date.toLocaleDateString('vi-VN', { dateStyle: 'full' })}</p>
      {entries.length ? <ol className="wn-timeline">{entries.map(appointment => (
        <li key={appointment.id}>
          <time>{appointment.appointmentAt.slice(11, 16)}</time>
          <div><strong>{staff.get(appointment.doctorId)?.fullName ?? ('Bác sĩ #' + appointment.doctorId)}</strong>
          <small>{statusLabels[appointment.status] ?? appointment.status}</small></div>
        </li>
      ))}</ol> : <p className="wn-muted">Không có lịch hẹn ngày này.</p>}
    </section>
  </aside>
}

export function Dashboard() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    const config = { signal: controller.signal }

    Promise.all([
      employeeApi.get('/employees', config),
      employeeApi.get('/employee-schedules', config),
      appointmentApi.get('/appointments', config),
    ]).then(([employees, schedules, appointments]) => {
      setData({ employees: employees.data, schedules: schedules.data, appointments: appointments.data })
    }).catch(error => {
      if (!axios.isCancel(error)) setError('Không tải được dữ liệu tổng quan. Hãy kiểm tra hai dịch vụ backend.')
    })

    return () => controller.abort()
  }, [])

  const [date, setDate] = useState(() => new Date())
  const day = dateKey(date)
  const staff = new Map(data?.employees.map(employee => [employee.id, employee]))
  const appointments = (data?.appointments ?? [])
    .filter(appointment => appointment.appointmentAt.startsWith(day + 'T'))
    .sort((first, second) => first.appointmentAt.localeCompare(second.appointmentAt))
  const schedules = (data?.schedules ?? [])
    .filter(schedule => schedule.workDate === day)
    .sort((first, second) => first.startTime.localeCompare(second.startTime))
  const totalByDepartment = new Map()
  for (const appointment of appointments) {
    const specialty = staff.get(appointment.doctorId)?.specialty || 'Chưa xác định'
    totalByDepartment.set(specialty, (totalByDepartment.get(specialty) ?? 0) + 1)
  }
  const stats = [
    ['Lịch hẹn', appointments.length],
    ['Chờ xác nhận', appointments.filter(appointment => appointment.status === 'PENDING').length],
    ['Đã xác nhận', appointments.filter(appointment => appointment.status === 'CONFIRMED').length],
    ['Bác sĩ có ca', new Set(schedules.map(schedule => schedule.employee.id)).size],
  ]

  return <>
    <div className="wn-intro"><div><h1>Tổng quan phòng khám</h1><p>Chọn ngày trên lịch để xem số liệu, lịch hẹn và ca trực.</p></div></div>
    {error && <p className="wn-card" role="alert">{error}</p>}
    {!error && !data && <p className="wn-card" role="status">Đang tải dữ liệu phòng khám…</p>}
    {data && <div className="wn-dashboard">
      <div className="wn-content">
        <div className="wn-stats">{stats.map(([label, total]) => (
          <section className="wn-card" key={label}>
            <h2>{label}</h2><div className="wn-number"><strong>{total}</strong></div>
          </section>
        ))}</div>
        <div className="wn-charts">
          <section className="wn-card">
            <h2>Lịch hẹn theo chuyên khoa</h2>
            {totalByDepartment.size ? <ul className="wn-departments">{[...totalByDepartment].map(([specialty, total]) => (
              <li key={specialty}><span>{specialty}</span><b>{total} lịch hẹn</b></li>
            ))}</ul> : <p className="wn-muted">Chưa có lịch hẹn ngày này.</p>}
          </section>
          <section className="wn-card">
            <h2>Ca trực bác sĩ</h2>
            {schedules.length ? <ul className="wn-list">{schedules.map(schedule => (
              <li key={schedule.id}>
                <div><strong>{schedule.employee.fullName}</strong><small>{schedule.employee.specialty}</small></div>
                <span className="wn-positive">{schedule.startTime.slice(0, 5)}–{schedule.endTime.slice(0, 5)}</span>
              </li>
            ))}</ul> : <p className="wn-muted">Chưa có ca trực ngày này.</p>}
          </section>
        </div>
      </div>
      <Calendar date={date} setDate={setDate} entries={appointments} staff={staff} />
    </div>}
  </>
}

export function ClientLayout() {
  return <><nav aria-label="Trang bệnh nhân"><Link to="/admin">Quản trị WellNest</Link></nav><Outlet /></>
}
