import { useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { errorMessage, isCancel } from '../../services/api'
import { employeeService, scheduleService } from '../../services/clinicServices'

function initials(fullName) {
  if (!fullName) return 'BS'
  const parts = fullName.trim().split(/\s+/)
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase()
  return (parts[parts.length - 2][0] + parts[parts.length - 1][0]).toUpperCase()
}

function formatShortDate(isoDate) {
  if (!isoDate) return ''
  const [y, m, d] = isoDate.split('-')
  return `${d}/${m}/${y}`
}

export default function ClientDoctorsPage() {
  const navigate = useNavigate()
  const [doctors, setDoctors] = useState([])
  const [schedules, setSchedules] = useState([])
  const [keyword, setKeyword] = useState('')
  const [specialty, setSpecialty] = useState('ALL')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    const config = { signal: controller.signal }

    Promise.all([
      employeeService.getAll(undefined, config),
      scheduleService.getAll(undefined, config),
    ])
      .then(([empData, schData]) => {
        setDoctors(empData.filter(emp => emp.role === 'DOCTOR' && emp.active))
        setSchedules(schData)
        setError('')
        setLoading(false)
      })
      .catch(err => {
        if (!isCancel(err)) {
          setError(errorMessage(err, 'Không tải được dữ liệu bác sĩ và ca trực.'))
          setLoading(false)
        }
      })

    return () => controller.abort()
  }, [])

  const specialties = useMemo(() => {
    const set = new Set(doctors.map(d => d.specialty).filter(Boolean))
    return ['ALL', ...set]
  }, [doctors])

  const todayStr = new Date().toISOString().slice(0, 10)

  const filteredDoctors = useMemo(() => {
    const q = keyword.trim().toLowerCase()
    return doctors.filter(doc => {
      if (specialty !== 'ALL' && doc.specialty !== specialty) return false
      if (!q) return true
      return (
        (doc.fullName ?? '').toLowerCase().includes(q) ||
        (doc.specialty ?? '').toLowerCase().includes(q)
      )
    })
  }, [doctors, keyword, specialty])

  function upcomingShiftsFor(doctorId) {
    return schedules
      .filter(s => s.employee?.id === doctorId && s.workDate >= todayStr)
      .sort((a, b) => (a.workDate + a.startTime).localeCompare(b.workDate + b.startTime))
  }

  return (
    <main className="wn-client-container">
      <header className="wn-page-header">
        <div>
          <h1>Bác sĩ &amp; Lịch trực</h1>
          <p>Chọn trực tiếp ca trực phù hợp để chuyển sang biểu mẫu đặt lịch với thông tin điền sẵn.</p>
        </div>
        <Link className="wn-btn wn-btn-navy" to="/booking">Đặt lịch tự do</Link>
      </header>

      <section className="wn-filter-panel">
        <input
          className="wn-filter-input"
          type="search"
          aria-label="Tìm bác sĩ theo tên hoặc chuyên khoa"
          placeholder="Tìm theo tên bác sĩ hoặc chuyên khoa…"
          value={keyword}
          onChange={e => setKeyword(e.target.value)}
        />
        <div className="wn-filter-bar" role="group" aria-label="Lọc theo chuyên khoa">
          {specialties.map(item => (
            <button
              type="button"
              key={item}
              className={'wn-pill' + (specialty === item ? ' active' : '')}
              onClick={() => setSpecialty(item)}
            >
              {item === 'ALL' ? 'Tất cả chuyên khoa' : item}
            </button>
          ))}
        </div>
      </section>

      {error && <p className="wn-alert-err" role="alert">{error}</p>}
      {loading && <p className="wn-c-card wn-c-muted">Đang tải danh sách bác sĩ…</p>}

      {!loading && !error && filteredDoctors.length === 0 && (
        <p className="wn-c-card wn-c-muted">Không tìm thấy bác sĩ phù hợp bộ lọc hiện tại.</p>
      )}

      {!loading && filteredDoctors.length > 0 && (
        <section className="wn-grid-2">
          {filteredDoctors.map(doc => {
            const shifts = upcomingShiftsFor(doc.id)
            return (
              <article className="wn-doc-card" key={doc.id}>
                <div className="wn-doc-top">
                  <span className="wn-avatar">{initials(doc.fullName)}</span>
                  <div className="wn-doc-meta">
                    <strong>{doc.fullName}</strong>
                    <span>{doc.specialty || 'Đa khoa'}</span>
                  </div>
                </div>

                <p className="wn-c-muted">
                  {doc.phone ? `ĐT: ${doc.phone}` : ''}
                  {doc.phone && doc.email ? '  •  ' : ''}
                  {doc.email ? `Email: ${doc.email}` : ''}
                </p>

                <div>
                  <p className="wn-c-muted" style={{ marginBottom: 8, fontWeight: 600 }}>
                    Ca trực sắp tới ({shifts.length}):
                  </p>
                  {shifts.length === 0 ? (
                    <p className="wn-c-muted">Chưa có ca trực sắp tới.</p>
                  ) : (
                    <div className="wn-shift-list">
                      {shifts.slice(0, 6).map(shift => (
                        <button
                          type="button"
                          key={shift.id}
                          className="wn-shift-chip"
                          onClick={() =>
                            navigate(
                              `/booking?doctorId=${doc.id}&date=${shift.workDate}&time=${shift.startTime.slice(0, 5)}`
                            )
                          }
                        >
                          {formatShortDate(shift.workDate)} • {shift.startTime.slice(0, 5)}–{shift.endTime.slice(0, 5)}
                        </button>
                      ))}
                    </div>
                  )}
                </div>

                <div className="wn-doc-actions">
                  <Link className="wn-btn wn-btn-navy wn-btn-sm" to={`/booking?doctorId=${doc.id}`}>
                    Đặt lịch với bác sĩ
                  </Link>
                </div>
              </article>
            )
          })}
        </section>
      )}
    </main>
  )
}
