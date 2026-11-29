import axios from 'axios'
import { useEffect, useState } from 'react'

const employeeApi = axios.create({
  baseURL: import.meta.env.VITE_EMPLOYEE_API_URL,
})

const appointmentApi = axios.create({
  baseURL: import.meta.env.VITE_APPOINTMENT_API_URL,
})

export default function App() {
  const [doctors, setDoctors] = useState([])
  const [doctorId, setDoctorId] = useState('')
  const [appointmentAt, setAppointmentAt] = useState('')
  const [scheduleHint, setScheduleHint] = useState('')
  const [loadError, setLoadError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [result, setResult] = useState(null)
  const appointmentDate = appointmentAt.slice(0, 10)

  useEffect(() => {
    const controller = new AbortController()

    employeeApi.get('/employees', { signal: controller.signal })
      .then(({ data }) => {
        setDoctors(data.filter(doctor => doctor.role === 'DOCTOR' && doctor.active))
      })
      .catch(error => {
        if (!axios.isCancel(error)) {
          setLoadError('Không tải được danh sách bác sĩ.')
        }
      })

    return () => controller.abort()
  }, [])

  useEffect(() => {
    if (!doctorId || !appointmentDate) return

    const controller = new AbortController()

    employeeApi.get(`/employee-schedules/doctor/${doctorId}`, {
      params: { date: appointmentDate },
      signal: controller.signal,
    })
      .then(({ data }) => {
        const timeRanges = new Set(data.map(({ startTime, endTime }) =>
          `${startTime.slice(0, 5)}–${endTime.slice(0, 5)}`
        ))

        setScheduleHint(timeRanges.size
          ? `Ca trực: ${[...timeRanges].join(', ')}`
          : 'Bác sĩ không có ca trực ngày này.')
      })
      .catch(error => {
        if (!axios.isCancel(error)) {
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
      const { data } = await appointmentApi.post('/appointments', {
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
        message: error.response?.data?.message ?? 'Không thể gửi yêu cầu đặt lịch.',
      })
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main>
      <h1>Đặt lịch khám</h1>
      {loadError && <p role="alert">{loadError}</p>}

      <form onSubmit={bookAppointment}>
        <p>
          <label>
            Mã bệnh nhân{' '}
            <input name="patientId" type="number" min="1" required />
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