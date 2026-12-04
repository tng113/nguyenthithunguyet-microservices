import '../wellnest-management.css'
import axios from 'axios'
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'

const appointmentApi = axios.create({
  baseURL: import.meta.env.VITE_APPOINTMENT_API_URL,
})

const statusLabels = {
  PENDING: 'Chờ xác nhận',
  CONFIRMED: 'Đã xác nhận',
  CANCELLED: 'Đã hủy',
  COMPLETED: 'Đã khám',
}

export default function AppointmentManagementPage() {
  const [appointments, setAppointments] = useState(null)
  const [draftStatuses, setDraftStatuses] = useState({})
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    const controller = new AbortController()

    appointmentApi.get('/appointments', { signal: controller.signal })
      .then(({ data }) => setAppointments(data))
      .catch(error => {
        if (!axios.isCancel(error)) {
          setError('Không tải được danh sách lịch hẹn.')
        }
      })

    return () => controller.abort()
  }, [])

  async function updateStatus(appointment, status) {
    setBusy(true)
    setError('')

    try {
      const { data } = await appointmentApi.put(`/appointments/${appointment.id}`, {
        patientId: appointment.patientId,
        doctorId: appointment.doctorId,
        appointmentAt: appointment.appointmentAt,
        reason: appointment.reason,
        status,
      })

      setAppointments(current => current.map(row =>
        row.id === appointment.id ? data : row
      ))
      setDraftStatuses(current => ({ ...current, [appointment.id]: data.status }))
    } catch (error) {
      setError(error.response?.data?.message ?? 'Không cập nhật được lịch hẹn.')
    } finally {
      setBusy(false)
    }
  }

  async function deleteAppointment(id) {
    if (!window.confirm(`Xóa lịch hẹn #${id}?`)) return

    setBusy(true)
    setError('')
    try {
      await appointmentApi.delete(`/appointments/${id}`)
      setAppointments(current => current.filter(row => row.id !== id))
    } catch (error) {
      setError(error.response?.data?.message ?? 'Không xóa được lịch hẹn.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="wn-management">
      <header className="wn-manage-header">
        <h1>Quản lý lịch hẹn</h1>
        <Link to="/" className="wn-action">Tạo lịch hẹn</Link>
      </header>

      {error && <p role="alert">{error}</p>}
      {!error && appointments === null && <p>Đang tải lịch hẹn…</p>}
      {appointments?.length === 0 && <p>Chưa có lịch hẹn.</p>}

      {appointments?.length > 0 && (
        <div className="wn-manage-table" tabIndex={0} role="region" aria-label="Danh sách">
        <table>
          <thead>
            <tr>
              <th scope="col">ID</th>
              <th scope="col">Mã bệnh nhân</th>
              <th scope="col">Mã bác sĩ</th>
              <th scope="col">Giờ khám</th>
              <th scope="col">Lý do</th>
              <th scope="col">Trạng thái</th>
              <th scope="col">Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {appointments.map(appointment => {
              const status = draftStatuses[appointment.id] ?? appointment.status

              return (
                <tr key={appointment.id}>
                  <td>{appointment.id}</td>
                  <td>{appointment.patientId}</td>
                  <td>{appointment.doctorId}</td>
                  <td>{appointment.appointmentAt.replace('T', ' ').slice(0, 16)}</td>
                  <td>{appointment.reason || '—'}</td>
                  <td>
                    <select
                      aria-label={`Trạng thái lịch hẹn ${appointment.id}`}
                      value={status} data-status={status}
                      disabled={busy}
                      onChange={event => {
                        const value = event.target.value
                        setDraftStatuses(current => ({
                          ...current,
                          [appointment.id]: value,
                        }))
                      }}
                    >
                      {Object.entries(statusLabels).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </td>
                  <td>
                    <button
                      type="button"
                      disabled={busy || status === appointment.status}
                      onClick={() => updateStatus(appointment, status)}
                    >
                      Lưu trạng thái
                    </button>
                    <button className="wn-delete"
                      type="button"
                      disabled={busy}
                      onClick={() => deleteAppointment(appointment.id)}
                    >
                      Xóa
                    </button>
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
        </div>
      )}
    </section>
  )
}