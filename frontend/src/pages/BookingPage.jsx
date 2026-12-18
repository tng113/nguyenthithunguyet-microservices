import { useEffect, useMemo, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { errorMessage, isCancel } from '../services/api'
import { appointmentService, employeeService, patientService, scheduleService } from '../services/clinicServices'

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

export default function BookingPage() {
  const [searchParams] = useSearchParams()
  const initialDoctorId = searchParams.get('doctorId') ?? ''
  const initialDate = searchParams.get('date') ?? ''
  const initialTime = searchParams.get('time') ?? ''
  const initialAppointmentAt = initialDate && initialTime ? `${initialDate}T${initialTime.slice(0, 5)}` : ''

  const [doctors, setDoctors] = useState([])
  const [allSchedules, setAllSchedules] = useState([])
  const [patients, setPatients] = useState(null)
  const [patientLoadFailed, setPatientLoadFailed] = useState(false)
  const [patientId, setPatientId] = useState('')
  const [doctorId, setDoctorId] = useState(initialDoctorId)
  const [appointmentAt, setAppointmentAt] = useState(initialAppointmentAt)
  const [scheduleHint, setScheduleHint] = useState('')
  const [loadError, setLoadError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [result, setResult] = useState(null)
  const appointmentDate = appointmentAt.slice(0, 10)

  useEffect(() => {
    const controller = new AbortController()
    const config = { signal: controller.signal }

    employeeService.getAll(undefined, config)
      .then(data => {
        setDoctors(data.filter(doctor => doctor.role === 'DOCTOR' && doctor.active))
      })
      .catch(error => {
        if (!isCancel(error)) {
          setLoadError('Không tải được danh sách bác sĩ.')
        }
      })

    scheduleService.getAll(undefined, config)
      .then(data => {
        setAllSchedules(data)
      })
      .catch(() => {
        // Bỏ qua lỗi danh sách tổng hợp; vẫn kiểm tra ca trực theo bác sĩ & ngày khi người dùng chọn.
      })

    patientService.getAll({ active: true }, config)
      .then(data => {
        setPatients(data)
        setPatientLoadFailed(false)
      })
      .catch(error => {
        if (!isCancel(error)) {
          setPatients([])
          setPatientLoadFailed(true)
        }
      })

    return () => controller.abort()
  }, [])

  useEffect(() => {
    if (!doctorId || !appointmentDate) return

    const controller = new AbortController()

    scheduleService.getByDoctor(doctorId, appointmentDate, { signal: controller.signal })
      .then(data => {
        const timeRanges = new Set(data.map(({ startTime, endTime }) =>
          `${startTime.slice(0, 5)}–${endTime.slice(0, 5)}`
        ))

        setScheduleHint(timeRanges.size
          ? `Ca trực ngày ${formatShortDate(appointmentDate)}: ${[...timeRanges].join(', ')}`
          : 'Bác sĩ không có ca trực ngày này.')
      })
      .catch(error => {
        if (!isCancel(error)) {
          setScheduleHint('Không tải được ca trực.')
        }
      })

    return () => controller.abort()
  }, [doctorId, appointmentDate])

  const selectedDoctor = useMemo(
    () => doctors.find(d => String(d.id) === String(doctorId)) ?? null,
    [doctors, doctorId]
  )

  const todayStr = new Date().toISOString().slice(0, 10)

  const doctorUpcomingShifts = useMemo(() => {
    if (!doctorId) return []
    return allSchedules
      .filter(s => String(s.employee?.id) === String(doctorId) && s.workDate >= todayStr)
      .sort((a, b) => (a.workDate + a.startTime).localeCompare(b.workDate + b.startTime))
  }, [allSchedules, doctorId, todayStr])

  function selectShift(shift) {
    const nextValue = `${shift.workDate}T${shift.startTime.slice(0, 5)}`
    setScheduleHint('')
    setAppointmentAt(nextValue)
  }

  async function bookAppointment(event) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    const submittedPatientId = Number(fields.get('patientId'))
    const submittedDoctorId = Number(fields.get('doctorId'))
    const submittedAt = String(fields.get('appointmentAt') ?? '')

    setSubmitting(true)
    setResult(null)

    try {
      const data = await appointmentService.create({
        patientId: submittedPatientId,
        doctorId: submittedDoctorId,
        appointmentAt: submittedAt,
        reason: fields.get('reason'),
      })

      setResult({
        ok: true,
        appointment: data,
        patientId: submittedPatientId,
        doctorName: selectedDoctor?.fullName ?? `Bác sĩ #${submittedDoctorId}`,
        appointmentAt: submittedAt,
        message: `Đã tạo lịch hẹn #${data.id}. Trạng thái: ${data.status}.`,
      })
    } catch (error) {
      setResult({
        ok: false,
        message: errorMessage(error, 'Không thể gửi yêu cầu đặt lịch.'),
      })
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="wn-client-container">
      <header className="wn-page-header">
        <div>
          <h1>Đặt lịch khám trực tuyến</h1>
          <p>Chọn bệnh nhân, bác sĩ và khung giờ trong ca trực để giữ chỗ tự động qua hệ thống.</p>
        </div>
        <Link className="wn-btn wn-btn-outline" to="/doctors">Xem lịch trực bác sĩ</Link>
      </header>

      <div className="wn-booking-grid">
        <section className="wn-booking-card">
          <h2 style={{ fontSize: 19, marginBottom: 4 }}>Thông tin đặt lịch</h2>
          <p className="wn-booking-subtitle">Điền đầy đủ thông tin để Appointment Service kiểm tra và xác nhận.</p>
          {loadError && <p className="wn-alert-err" role="alert">{loadError}</p>}

          <form className="wn-booking-form" onSubmit={bookAppointment}>
            <label>
              Bệnh nhân
              {patients && patients.length > 0 ? (
                <select name="patientId" value={patientId} onChange={e => setPatientId(e.target.value)} required>
                  <option value="" disabled>Chọn bệnh nhân</option>
                  {patients.map(p => (
                    <option key={p.id} value={p.id}>
                      #{p.id} - {p.fullName} ({p.phone})
                    </option>
                  ))}
                </select>
              ) : (
                <>
                  <input name="patientId" type="number" min="1" value={patientId}
                    onChange={e => setPatientId(e.target.value)} placeholder="Nhập mã bệnh nhân (ví dụ: 1)" required />
                  {patientLoadFailed && (
                    <small className="wn-hint">
                      Không kết nối được Patient Service (port 8083), vui lòng nhập mã bệnh nhân trực tiếp.
                    </small>
                  )}
                </>
              )}
            </label>

            <label>
              Bác sĩ
              <select name="doctorId" value={doctorId}
                      onChange={event => {
                        setScheduleHint('')
                        setDoctorId(event.target.value)
                      }} required>
                <option value="" disabled>Chọn bác sĩ</option>
                {doctors.map(doctor => (
                  <option key={doctor.id} value={doctor.id}>
                    {doctor.fullName} — {doctor.specialty || 'Chưa cập nhật chuyên khoa'}
                  </option>
                ))}
              </select>
            </label>

            {doctorUpcomingShifts.length > 0 && (
              <div>
                <p className="wn-c-muted" style={{ fontWeight: 600, marginBottom: 8 }}>
                  Chọn nhanh ca trực sắp tới của bác sĩ:
                </p>
                <div className="wn-shift-list">
                  {doctorUpcomingShifts.slice(0, 8).map(shift => {
                    const chipValue = `${shift.workDate}T${shift.startTime.slice(0, 5)}`
                    return (
                      <button
                        type="button"
                        key={shift.id}
                        className={'wn-shift-chip' + (appointmentAt === chipValue ? ' active' : '')}
                        onClick={() => selectShift(shift)}
                      >
                        {formatShortDate(shift.workDate)} • {shift.startTime.slice(0, 5)}–{shift.endTime.slice(0, 5)}
                      </button>
                    )
                  })}
                </div>
              </div>
            )}

            <label>
              Giờ khám
              <input name="appointmentAt" type="datetime-local" value={appointmentAt}
                     onChange={event => {
                       const value = event.target.value
                       if (value.slice(0, 10) !== appointmentDate) {
                         setScheduleHint('')
                       }
                       setAppointmentAt(value)
                     }} required />
            </label>

            {doctorId && appointmentDate && (
              <p className="wn-shift-hint" role="status">{scheduleHint || 'Đang tải ca trực…'}</p>
            )}

            <label>
              Lý do khám
              <textarea name="reason" maxLength={255} placeholder="Mô tả ngắn triệu chứng hoặc nhu cầu khám…" />
            </label>

            <button type="submit" disabled={submitting || doctors.length === 0}>
              {submitting ? 'Đang gửi yêu cầu…' : 'Xác nhận đặt lịch'}
            </button>
          </form>

          {result && !result.ok && (
            <p className="wn-alert-err" role="alert">{result.message}</p>
          )}

          {result && result.ok && (
            <div className="wn-receipt" role="status">
              <strong>Đặt lịch thành công — Mã lịch hẹn #{result.appointment.id}</strong>
              <p>
                Bác sĩ: <strong>{result.doctorName}</strong> • Thời gian:{' '}
                <strong>{result.appointmentAt.replace('T', ' ')}</strong>
              </p>
              <p>
                Trạng thái hiện tại: <span className="wn-badge wn-badge-pending">{result.appointment.status}</span>
              </p>
              <div>
                <Link className="wn-btn wn-btn-navy wn-btn-sm" to={`/my-appointments?patientId=${result.patientId}`}>
                  Xem lịch hẹn của tôi →
                </Link>
              </div>
            </div>
          )}
        </section>

        <aside className="wn-booking-aside">
          <section className="wn-c-card">
            <div className="wn-c-card-head">
              <h2>Thông tin bác sĩ</h2>
              <span className="wn-badge wn-badge-ok">Trực tuyến</span>
            </div>

            {selectedDoctor ? (
              <div style={{ display: 'grid', gap: 12 }}>
                <div className="wn-doc-top">
                  <span className="wn-avatar">{initials(selectedDoctor.fullName)}</span>
                  <div className="wn-doc-meta">
                    <strong>{selectedDoctor.fullName}</strong>
                    <span>{selectedDoctor.specialty || 'Đa khoa'}</span>
                  </div>
                </div>
                <p className="wn-c-muted">
                  {selectedDoctor.phone ? `ĐT: ${selectedDoctor.phone}` : ''}
                  {selectedDoctor.phone && selectedDoctor.email ? ' • ' : ''}
                  {selectedDoctor.email || ''}
                </p>

                <div>
                  <strong style={{ fontSize: 13 }}>Ca trực sắp tới</strong>
                  {doctorUpcomingShifts.length > 0 ? (
                    <ol className="wn-client-timeline">
                      {doctorUpcomingShifts.slice(0, 6).map(shift => (
                        <li key={shift.id}>
                          <time>{formatShortDate(shift.workDate).slice(0, 5)}</time>
                          <div>
                            <strong>{shift.startTime.slice(0, 5)} – {shift.endTime.slice(0, 5)}</strong>
                            <small>Tối đa {shift.maxPatients} bệnh nhân</small>
                          </div>
                        </li>
                      ))}
                    </ol>
                  ) : (
                    <p className="wn-c-muted" style={{ marginTop: 6 }}>
                      Bác sĩ chưa có ca trực sắp tới.
                    </p>
                  )}
                </div>
              </div>
            ) : (
              <p className="wn-c-muted">
                Vui lòng chọn một bác sĩ ở biểu mẫu bên trái để xem chuyên khoa và các ca trực sắp tới.
              </p>
            )}
          </section>

          <section className="wn-c-card">
            <h2>Lưu ý khi đi khám</h2>
            <ul className="wn-client-timeline">
              <li>
                <time>15 phút</time>
                <div>
                  <strong>Có mặt trước giờ hẹn</strong>
                  <small>Mang theo CCCD hoặc mã bệnh nhân để tiếp tân xác nhận nhanh.</small>
                </div>
              </li>
              <li>
                <time>07:30</time>
                <div>
                  <strong>Giờ mở cửa hàng ngày</strong>
                  <small>Phòng khám tiếp nhận liên tục đến 20:00 kể cả cuối tuần.</small>
                </div>
              </li>
              <li>
                <time>1900</time>
                <div>
                  <strong>Hỗ trợ thay đổi lịch</strong>
                  <small>Có thể hủy lịch đang chờ xác nhận ngay tại mục Tra cứu lịch hẹn.</small>
                </div>
              </li>
            </ul>
          </section>
        </aside>
      </div>
    </main>
  )
}
