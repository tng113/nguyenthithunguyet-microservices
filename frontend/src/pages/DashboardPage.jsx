import { useEffect, useState } from 'react'
import { isCancel } from '../services/api'
import {
  appointmentService,
  employeeService,
  invoiceService,
  patientService,
  scheduleService,
} from '../services/clinicServices'
import '../wellnest.css'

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

function Calendar({ date, setDate, entries, staff }) {
  const today = new Date()
  const [month, setMonth] = useState(() => new Date(date.getFullYear(), date.getMonth(), 1))
  const year = month.getFullYear()
  const monthNumber = month.getMonth()
  const count = new Date(year, monthNumber + 1, 0).getDate()
  const offset = (month.getDay() + 6) % 7
  const selected = String(date.toDateString())

  return (
    <aside className="wn-agenda">
      <section className="wn-card">
        <div className="wn-card-title">
          <h2>{month.toLocaleDateString('vi-VN', { month: 'long', year: 'numeric' })}</h2>
          <div>
            <button type="button" aria-label="Tháng trước" onClick={() => setMonth(new Date(year, monthNumber - 1, 1))}>‹</button>
            <button type="button" aria-label="Tháng sau" onClick={() => setMonth(new Date(year, monthNumber + 1, 1))}>›</button>
          </div>
        </div>
        <div className="wn-calendar">
          {['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'].map((day, index) => <small key={index}>{day}</small>)}
          {Array.from({ length: offset }, (_, index) => <span key={'blank' + index} />)}
          {Array.from({ length: count }, (_, index) => {
            const day = new Date(year, monthNumber, index + 1)
            return (
              <button
                type="button"
                key={index}
                aria-label={day.toLocaleDateString('vi-VN', { dateStyle: 'full' })}
                aria-pressed={selected === day.toDateString()}
                aria-current={today.toDateString() === day.toDateString() ? 'date' : undefined}
                onClick={() => setDate(day)}
              >
                {index + 1}
              </button>
            )
          })}
        </div>
      </section>
      <section className="wn-card">
        <h2>Lịch trong ngày</h2>
        <p className="wn-muted">{date.toLocaleDateString('vi-VN', { dateStyle: 'full' })}</p>
        {entries.length ? (
          <ol className="wn-timeline">
            {entries.map(appointment => (
              <li key={appointment.id}>
                <time>{appointment.appointmentAt.slice(11, 16)}</time>
                <div>
                  <strong>{staff.get(appointment.doctorId)?.fullName ?? ('Bác sĩ #' + appointment.doctorId)}</strong>
                  <small>{statusLabels[appointment.status] ?? appointment.status}</small>
                </div>
              </li>
            ))}
          </ol>
        ) : <p className="wn-muted">Không có lịch hẹn ngày này.</p>}
      </section>
    </aside>
  )
}

export default function DashboardPage() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    const config = { signal: controller.signal }

    Promise.all([
      employeeService.getAll(undefined, config),
      scheduleService.getAll(undefined, config),
      appointmentService.getAll(undefined, config),
    ])
      .then(async ([employees, schedules, appointments]) => {
        const [patientsResult, summaryResult] = await Promise.allSettled([
          patientService.getAll(undefined, config),
          invoiceService.summary(),
        ])
        setData({
          employees,
          schedules,
          appointments,
          totalPatients: patientsResult.status === 'fulfilled' ? patientsResult.value.length : null,
          revenueSummary: summaryResult.status === 'fulfilled' ? summaryResult.value : null,
        })
      })
      .catch(err => {
        if (!isCancel(err)) {
          setError('Không tải được dữ liệu tổng quan. Hãy kiểm tra các dịch vụ backend.')
        }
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

  const paidRevenueText = data?.revenueSummary
    ? Number(data.revenueSummary.totalPaidRevenue ?? 0).toLocaleString('vi-VN') + ' đ'
    : '—'

  const stats = [
    ['Lịch hẹn', appointments.length],
    ['Chờ xác nhận', appointments.filter(appointment => appointment.status === 'PENDING').length],
    ['Bác sĩ có ca', new Set(schedules.map(schedule => schedule.employee.id)).size],
    ['Tổng bệnh nhân', data?.totalPatients ?? '—'],
    ['Doanh thu đã thu', paidRevenueText],
  ]

  return (
    <>
      <div className="wn-intro">
        <div>
          <h1>Tổng quan phòng khám</h1>
          <p>Chọn ngày trên lịch để xem số liệu, lịch hẹn và ca trực.</p>
        </div>
      </div>
      {error && <p className="wn-card" role="alert">{error}</p>}
      {!error && !data && <p className="wn-card" role="status">Đang tải dữ liệu phòng khám…</p>}
      {data && (
        <div className="wn-dashboard">
          <div className="wn-content">
            <div className="wn-stats">
              {stats.map(([label, total]) => (
                <section className="wn-card" key={label}>
                  <h2>{label}</h2>
                  <div className="wn-number"><strong>{total}</strong></div>
                </section>
              ))}
            </div>
            <div className="wn-charts">
              <section className="wn-card">
                <h2>Lịch hẹn theo chuyên khoa</h2>
                {totalByDepartment.size ? (
                  <ul className="wn-departments">
                    {[...totalByDepartment].map(([specialty, total]) => (
                      <li key={specialty}><span>{specialty}</span><b>{total} lịch hẹn</b></li>
                    ))}
                  </ul>
                ) : <p className="wn-muted">Chưa có lịch hẹn ngày này.</p>}
              </section>
              <section className="wn-card">
                <h2>Ca trực bác sĩ</h2>
                {schedules.length ? (
                  <ul className="wn-list">
                    {schedules.map(schedule => (
                      <li key={schedule.id}>
                        <div><strong>{schedule.employee.fullName}</strong><small>{schedule.employee.specialty}</small></div>
                        <span className="wn-positive">{schedule.startTime.slice(0, 5)}–{schedule.endTime.slice(0, 5)}</span>
                      </li>
                    ))}
                  </ul>
                ) : <p className="wn-muted">Chưa có ca trực ngày này.</p>}
              </section>
            </div>
          </div>
          <Calendar date={date} setDate={setDate} entries={appointments} staff={staff} />
        </div>
      )}
    </>
  )
}
