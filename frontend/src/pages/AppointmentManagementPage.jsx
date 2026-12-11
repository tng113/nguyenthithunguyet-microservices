import '../wellnest-management.css'
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { errorMessage, isCancel } from '../services/api'
import { appointmentService } from '../services/clinicServices'

const statusLabels = {
  PENDING: 'Chờ xác nhận',
  CONFIRMED: 'Đã xác nhận',
  CANCELLED: 'Đã hủy',
  COMPLETED: 'Đã khám',
}

export default function AppointmentManagementPage() {
  const [appointments, setAppointments] = useState(null)
  const [draftStatuses, setDraftStatuses] = useState({})
  const [statusFilter, setStatusFilter] = useState('')
  const [keyword, setKeyword] = useState('')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    const controller = new AbortController()

    appointmentService.getAll(undefined, { signal: controller.signal })
      .then(data => setAppointments(data))
      .catch(err => {
        if (!isCancel(err)) {
          setError(errorMessage(err, 'Không tải được danh sách lịch hẹn.'))
        }
      })

    return () => controller.abort()
  }, [])

  async function updateStatus(appointment, status) {
    setBusy(true)
    setError('')
    setNotice('')

    try {
      const data = await appointmentService.updateStatus(appointment.id, { status })

      setAppointments(current => current.map(row =>
        row.id === appointment.id ? data : row
      ))
      setDraftStatuses(current => ({ ...current, [appointment.id]: data.status }))
      setNotice(`Đã cập nhật trạng thái lịch hẹn #${appointment.id}.`)
    } catch (err) {
      setError(errorMessage(err, 'Không cập nhật được lịch hẹn.'))
    } finally {
      setBusy(false)
    }
  }

  async function deleteAppointment(id) {
    if (!window.confirm(`Xóa lịch hẹn #${id}?`)) return

    setBusy(true)
    setError('')
    setNotice('')
    try {
      await appointmentService.remove(id)
      setAppointments(current => current.filter(row => row.id !== id))
      setNotice(`Đã xóa lịch hẹn #${id}.`)
    } catch (err) {
      setError(errorMessage(err, 'Không xóa được lịch hẹn.'))
    } finally {
      setBusy(false)
    }
  }

  const q = keyword.trim().toLowerCase()
  const visible = (appointments ?? []).filter(item => {
    if (statusFilter && item.status !== statusFilter) return false
    if (!q) return true
    return String(item.id).includes(q)
      || String(item.patientId).includes(q)
      || String(item.doctorId).includes(q)
      || (item.reason ?? '').toLowerCase().includes(q)
  })

  return (
    <section className="wn-management">
      <header className="wn-manage-header">
        <h1>Quản lý lịch hẹn</h1>
        <Link to="/" className="wn-action">Tạo lịch hẹn</Link>
      </header>

      <p>
        <select aria-label="Lọc trạng thái" value={statusFilter} onChange={e => setStatusFilter(e.target.value)}>
          <option value="">Tất cả trạng thái</option>
          {Object.entries(statusLabels).map(([value, label]) => (
            <option key={value} value={value}>{label}</option>
          ))}
        </select>{' '}
        <input aria-label="Tìm lịch hẹn" placeholder="Tìm theo ID, BN, BS, lý do…" value={keyword} onChange={e => setKeyword(e.target.value)} />
      </p>

      {notice && <p role="status">{notice}</p>}
      {error && <p role="alert">{error}</p>}
      {!error && appointments === null && <p>Đang tải lịch hẹn…</p>}
      {appointments?.length === 0 && <p>Chưa có lịch hẹn.</p>}

      {visible.length > 0 && (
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
              {visible.map(appointment => {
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
                        value={status}
                        data-status={status}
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
                      <button
                        className="wn-delete"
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
