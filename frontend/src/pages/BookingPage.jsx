import { useEffect, useState } from 'react'
import { errorMessage, isCancel } from '../services/api'
import { appointmentService, employeeService, patientService, scheduleService } from '../services/clinicServices'

export default function BookingPage() {
  const [doctors, setDoctors] = useState([])
  const [patients, setPatients] = useState(null)
  const [patientId, setPatientId] = useState('')
  const [doctorId, setDoctorId] = useState('')
  const [appointmentAt, setAppointmentAt] = useState('')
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

    patientService.getAll({ active: true }, config)
      .then(data => setPatients(data))
      .catch(error => {
        if (!isCancel(error)) {
          setPatients([])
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
          ? `Ca trực: ${[...timeRanges].join(', ')}`
          : 'Bác sĩ không có ca trực ngày này.')
      })
      .catch(error => {
        if (!isCancel(error)) {
          setScheduleHint('Không tải được ca trực.')
        }
      })

    return () => controller.abort()
  }, [doctorId, appointmentDate])

  async function bookAppointment(event) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)

    setSubmitting(true)
    setResult(null)

    try {
      const data = await appointmentService.create({
        patientId: Number(fields.get('patientId')),
        doctorId: Number(fields.get('doctorId')),
        appointmentAt: fields.get('appointmentAt'),
        reason: fields.get('reason'),
      })

      setResult({
        ok: true,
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
    <main style={{ maxWidth: 560, margin: '2rem auto', padding: '0 1rem' }}>
      <h1>Đặt lịch khám</h1>
      {loadError && <p role="alert">{loadError}</p>}

      <form onSubmit={bookAppointment}>
        <p>
          <label>
            Bệnh nhân{' '}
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
              <input name="patientId" type="number" min="1" value={patientId}
                onChange={e => setPatientId(e.target.value)} placeholder="Nhập mã bệnh nhân" required />
            )}
          </label>
        </p>

        <p>
          <label>
            Bác sĩ{' '}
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
        </p>

        <p>
          <label>
            Giờ khám{' '}
            <input name="appointmentAt" type="datetime-local" value={appointmentAt}
                   onChange={event => {
                     const value = event.target.value
                     if (value.slice(0, 10) !== appointmentDate) {
                       setScheduleHint('')
                     }
                     setAppointmentAt(value)
                   }} required />
          </label>
        </p>
        {doctorId && appointmentDate && (
          <p role="status">{scheduleHint || 'Đang tải ca trực…'}</p>
        )}

        <p>
          <label>
            Lý do khám{' '}
            <textarea name="reason" maxLength={255} />
          </label>
        </p>

        <button type="submit" disabled={submitting || doctors.length === 0}>
          {submitting ? 'Đang gửi…' : 'Đặt lịch'}
        </button>
      </form>

      {result && <p role={result.ok ? 'status' : 'alert'}>{result.message}</p>}
    </main>
  )
}
