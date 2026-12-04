import { useEffect, useRef, useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router-dom'
import './wellnest.css'

const navigation = [
  ['/admin', '▦', 'Tổng quan'],
  ['/admin/appointments', '▣', 'Lịch hẹn'],
  ['/admin/employees', '♙', 'Nhân viên'],
  ['/admin/employee-schedules', '◷', 'Lịch trực bác sĩ'],
]
const reports = ['Vật tư phòng khám sắp hết', 'Máy in lễ tân cần kiểm tra']
const messages = ['Lễ tân: Vui lòng kiểm tra lịch buổi sáng.', 'Điều dưỡng: Phòng khám Da liễu đã sẵn sàng.']
const stats = [
  ['Lịch hẹn', 128, 9], ['Bệnh nhân', 245, 16], ['Bác sĩ có ca', 12, -2], ['Hóa đơn', 82, 5],
]
const ageData = [[24, 63, 17], [35, 81, 22], [29, 71, 27], [46, 95, 24], [31, 77, 31], [42, 88, 38], [37, 102, 30]]
const revenue = {
  Week: [[320, 400, 365, 520, 450, 580, 560], [170, 210, 185, 270, 245, 300, 285]],
  Month: [[1200, 1550, 1420, 1910], [680, 840, 790, 1060]],
  Year: [[4120, 4870, 5520, 6280, 6900, 7760], [2350, 2680, 3000, 3480, 3900, 4280]],
}
const sampleEvents = [
  [4, '08:00', 'Tai – Mũi – Họng', 'Nguyễn Thanh Minh'],
  [4, '09:00', 'Nội tổng quát', 'Trần Mai Anh'],
  [4, '11:00', 'Da liễu', 'Lê Đức Huy'],
  [5, '10:00', 'Da liễu', 'Lê Đức Huy'],
  [8, '09:00', 'Tai – Mũi – Họng', 'Nguyễn Thanh Minh'],
]
const departments = [['Tai – Mũi – Họng', 45], ['Nội tổng quát', 35], ['Da liễu', 20]]
const physicians = [['Nguyễn Thanh Minh', 'Tai – Mũi – Họng', true], ['Trần Mai Anh', 'Nội tổng quát', true], ['Lê Đức Huy', 'Da liễu', false]]

export function AdminLayout() {
  const [query, setQuery] = useState('')
  const [panel, setPanel] = useState(null)
  const [unread, setUnread] = useState(true)
  const [alertsUnread, setAlertsUnread] = useState(true)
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
          <button type="button" onClick={() => { setUnread(false); toggle('messages') }}><span aria-hidden="true">✉</span>Tin nhắn{unread && <b className="wn-count">{messages.length}</b>}</button>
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
            <button className="wn-bell" onClick={() => { setAlertsUnread(false); toggle('alerts') }} aria-label="Thông báo">🔔{alertsUnread && <i />}</button>
            <button className="wn-profile" onClick={() => toggle('profile')}><span>TN</span> Thu Nguyệt</button>
          </div>
          {panel && <div className="wn-pop wn-panel">
            <button className="wn-close" onClick={() => setPanel(null)} aria-label="Đóng bảng">×</button>
            {panel === 'settings' && <label><input type="checkbox" checked={compact} onChange={event => setCompact(event.target.checked)} /> Thu gọn khoảng cách</label>}
            {panel === 'profile' && <><strong>Thu Nguyệt</strong><p>Quản trị viên mẫu</p></>}
            {panel === 'messages' && <><strong>Tin nhắn</strong>{messages.map(message => <p key={message}>{message}</p>)}</>}
            {panel === 'alerts' && <><strong>Thông báo</strong>{reports.map(report => <p key={report}>{report}</p>)}</>}
          </div>}
        </header>
        <main className="wn-main"><Outlet /></main>
      </div>
    </div>
  )
}

function RevenueChart({ period }) {
  const canvas = useRef(null)

  useEffect(() => {
    const ctx = canvas.current.getContext('2d')
    const { width, height } = canvas.current
    const series = revenue[period]
    const maximum = Math.max(...series.flat()) * 1.15
    const left = 30
    const top = 16
    const bottom = height - 22
    ctx.clearRect(0, 0, width, height)
    ctx.font = '12px sans-serif'
    ctx.fillStyle = '#52667c'
    for (let index = 0; index <= 4; index += 1) {
      const y = top + (bottom - top) * index / 4
      ctx.fillText(Math.round(maximum * (4 - index) / 4), 0, y - 3)
      ctx.strokeStyle = '#e3ecef'
      ctx.beginPath()
      ctx.moveTo(left, y)
      ctx.lineTo(width - 10, y)
      ctx.stroke()
    }
    series.forEach((values, index) => {
      ctx.strokeStyle = index === 0 ? '#1e3a5f' : '#28a59f'
      ctx.lineWidth = 3
      ctx.beginPath()
      values.forEach((value, point) => {
        const x = left + (width - left - 10) * point / (values.length - 1)
        const y = bottom - (bottom - top) * value / maximum
        if (point === 0) ctx.moveTo(x, y)
        else ctx.lineTo(x, y)
      })
      ctx.stroke()
    })
  }, [period])

  return <canvas ref={canvas} width="480" height="205" role="img" aria-label={'Thu nhập và chi phí mẫu theo ' + { Week: 'tuần', Month: 'tháng', Year: 'năm' }[period]} />
}

function Calendar() {
  const today = new Date()
  const [date, setDate] = useState(new Date(2026, 11, 4))
  const [month, setMonth] = useState(new Date(2026, 11, 1))
  const year = month.getFullYear()
  const monthNumber = month.getMonth()
  const count = new Date(year, monthNumber + 1, 0).getDate()
  const offset = (month.getDay() + 6) % 7
  const selected = String(date.toDateString())
  const entries = date.getFullYear() === 2026 && date.getMonth() === 11
    ? sampleEvents.filter(([day]) => day === date.getDate())
    : []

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
      {entries.length ? <ol className="wn-timeline">{entries.map(([, hour, specialty, doctor]) => (
        <li key={hour}><time>{hour}</time><div><strong>{specialty}</strong><small>{doctor}</small></div></li>
      ))}</ol> : <p className="wn-muted">Không có lịch hẹn ngày này.</p>}
    </section>
  </aside>
}

export function Dashboard() {
  const [period, setPeriod] = useState('Week')
  const [ageGroup, setAgeGroup] = useState(null)
  return <>
    <div className="wn-intro"><div><h1>Tổng quan phòng khám</h1><p>Theo dõi lịch hẹn, ca trực và hoạt động phòng khám.</p></div><span>Dữ liệu mẫu</span></div>
    <div className="wn-dashboard">
      <div className="wn-content">
        <div className="wn-stats">{stats.map(([label, total, delta]) => (
          <section className="wn-card" key={label}>
            <h2>{label}</h2><div className="wn-number"><strong>{total}</strong>
            <span className={delta > 0 ? 'wn-positive' : 'wn-negative'}>{delta > 0 ? '+' : ''}{(delta / (total - delta) * 100).toFixed(1)}%</span></div>
            <small className="wn-muted">{Math.abs(delta)} {delta > 0 ? 'nhiều hơn' : 'ít hơn'} hôm qua</small>
          </section>
        ))}</div>
        <div className="wn-charts">
          <section className="wn-card">
            <h2>Bệnh nhân theo độ tuổi</h2><p className="wn-legend"><span>Trẻ em</span><span>Người lớn</span><span>Người cao tuổi</span></p>
            <div className="wn-bars">{ageData.map((values, index) => (
              <button type="button" key={index} className="wn-bar-group" aria-label={'Ngày ' + (index + 1) + ': trẻ em ' + values[0] + ', người lớn ' + values[1] + ', người cao tuổi ' + values[2]} onFocus={() => setAgeGroup(index)} onBlur={() => setAgeGroup(null)} onMouseEnter={() => setAgeGroup(index)} onMouseLeave={() => setAgeGroup(null)}>
                <span className="wn-columns">{values.map((value, bar) => <i key={bar} style={{ height: (value / 110 * 100) + '%' }} />)}</span>
                <small>{index + 1}/12</small>{ageGroup === index && <span role="tooltip" className="wn-tooltip">{values.join(' / ')}</span>}
              </button>
            ))}</div>
          </section>
          <section className="wn-card">
            <div className="wn-card-title"><h2>Doanh thu</h2><div className="wn-period">{Object.keys(revenue).map(option => <button key={option} aria-pressed={period === option} onClick={() => setPeriod(option)}>{{ Week: 'Tuần', Month: 'Tháng', Year: 'Năm' }[option]}</button>)}</div></div>
            <p className="wn-legend"><span>Chi phí</span><span>Thu nhập</span></p>
            <RevenueChart period={period} />
          </section>
        </div>
        <div className="wn-details">
          <section className="wn-card"><h2>Bệnh nhân theo chuyên khoa</h2>
            <div className="wn-donut" aria-hidden="true"><strong>100</strong></div>
            <ul className="wn-departments">{departments.map(([name, percent]) => <li key={name}><span>{name}</span><b>{percent}%</b></li>)}</ul>
          </section>
          <section className="wn-card"><h2>Lịch trực bác sĩ</h2><ul className="wn-list">{physicians.map(([name, specialty, available]) => (
            <li key={name}><div><strong>{name}</strong><small>{specialty}</small></div><span className={available ? 'wn-positive' : 'wn-negative'}>{available ? 'Có ca' : 'Không có ca'}</span></li>
          ))}</ul></section>
          <section className="wn-card"><h2>Báo cáo sự cố</h2><ul className="wn-list">{reports.map(report => <li key={report}>{report}</li>)}</ul></section>
        </div>
      </div>
      <Calendar />
    </div>
  </>
}

export function ClientLayout() {
  return <><nav aria-label="Trang bệnh nhân"><Link to="/admin">Quản trị WellNest</Link></nav><Outlet /></>
}
