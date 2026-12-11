import '../wellnest-management.css'
import { useEffect, useState } from 'react'
import { errorMessage, isCancel } from '../services/api'
import { employeeService, scheduleService } from '../services/clinicServices'

const emptyForm = {
  doctorId: '',
  workDate: '',
  startTime: '',
  endTime: '',
  maxPatients: '12',
}

export default function EmployeeScheduleManagementPage() {
  const [schedules, setSchedules] = useState(null)
  const [doctors, setDoctors] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    const controller = new AbortController()
    const options = { signal: controller.signal }

    Promise.all([
      scheduleService.getAll(undefined, options),
      employeeService.getAll(undefined, options),
    ])
      .then(([scheduleData, employeeData]) => {
        setSchedules(scheduleData)
        setDoctors(employeeData.filter(employee => employee.role === 'DOCTOR'))
      })
      .catch(err => {
        if (!isCancel(err)) {
          setError(errorMessage(err, 'Không tải được danh sách ca trực hoặc bác sĩ.'))
        }
      })

    return () => controller.abort()
  }, [])

  function changeField(event) {
    const { name, value } = event.target
    setForm(current => ({ ...current, [name]: value }))
  }

  function resetForm() {
    setEditingId(null)
    setForm(emptyForm)
  }

  function editSchedule(schedule) {
    setError('')
    setNotice('')
    setEditingId(schedule.id)
    setForm({
      doctorId: String(schedule.employee.id),
      workDate: schedule.workDate,
      startTime: schedule.startTime,
      endTime: schedule.endTime,
      maxPatients: String(schedule.maxPatients),
    })
  }

  async function saveSchedule(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    setNotice('')

    const payload = {
      employee: { id: Number(form.doctorId) },
      workDate: form.workDate,
      startTime: form.startTime,
      endTime: form.endTime,
      maxPatients: Number(form.maxPatients),
    }

    try {
      if (editingId === null) {
        const data = await scheduleService.create(payload)
        setSchedules(current => [...current, data])
        setNotice('Thêm ca trực thành công.')
      } else {
        const data = await scheduleService.update(editingId, payload)
        setSchedules(current => current.map(schedule =>
          schedule.id === editingId ? data : schedule
        ))
        setNotice('Cập nhật ca trực thành công.')
      }
      resetForm()
    } catch (err) {
      setError(errorMessage(err, 'Không lưu được ca trực.'))
    } finally {
      setBusy(false)
    }
  }

  async function deleteSchedule(schedule) {
    if (!window.confirm(`Xóa ca trực #${schedule.id}?`)) return

    setBusy(true)
    setError('')
    setNotice('')
    try {
      await scheduleService.remove(schedule.id)
      setSchedules(current => current.filter(row => row.id !== schedule.id))
      if (editingId === schedule.id) resetForm()
      setNotice('Đã xóa ca trực.')
    } catch (err) {
      setError(errorMessage(err, 'Không xóa được ca trực.'))
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="wn-management">
      <h1>Quản lý ca trực</h1>

      <form onSubmit={saveSchedule}>
        <fieldset disabled={busy || schedules === null}>
          <legend>{editingId === null ? 'Thêm ca trực' : 'Sửa ca trực'}</legend>

          <label>
            Bác sĩ{' '}
            <select name="doctorId" value={form.doctorId} onChange={changeField} required>
              <option value="">Chọn bác sĩ</option>
              {doctors.map(doctor => (
                <option key={doctor.id} value={doctor.id}>{doctor.fullName}</option>
              ))}
            </select>
          </label>

          <label>
            Ngày trực{' '}
            <input name="workDate" type="date" value={form.workDate}
              onChange={changeField} required />
          </label>

          <label>
            Bắt đầu{' '}
            <input name="startTime" type="time" step="1" value={form.startTime}
              onChange={changeField} required />
          </label>

          <label>
            Kết thúc{' '}
            <input name="endTime" type="time" step="1" value={form.endTime}
              onChange={changeField} required />
          </label>

          <label>
            Số bệnh nhân tối đa{' '}
            <input name="maxPatients" type="number" min="1" value={form.maxPatients}
              onChange={changeField} required />
          </label>

          <button type="submit">{editingId === null ? 'Thêm' : 'Lưu thay đổi'}</button>
          {editingId !== null && (
            <button type="button" onClick={resetForm}>Hủy sửa</button>
          )}
        </fieldset>
      </form>

      {notice && <p role="status">{notice}</p>}
      {error && <p role="alert">{error}</p>}
      {!error && schedules === null && <p>Đang tải ca trực…</p>}
      {schedules?.length === 0 && <p>Chưa có ca trực.</p>}

      {schedules?.length > 0 && (
        <div className="wn-manage-table" tabIndex={0} role="region" aria-label="Danh sách">
          <table>
            <thead>
              <tr>
                <th scope="col">ID</th>
                <th scope="col">Bác sĩ</th>
                <th scope="col">Ngày trực</th>
                <th scope="col">Giờ trực</th>
                <th scope="col">Số bệnh nhân tối đa</th>
                <th scope="col">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {schedules.map(schedule => (
                <tr key={schedule.id}>
                  <td>{schedule.id}</td>
                  <td>{schedule.employee.fullName}</td>
                  <td>{schedule.workDate}</td>
                  <td>{schedule.startTime.slice(0, 5)}–{schedule.endTime.slice(0, 5)}</td>
                  <td>{schedule.maxPatients}</td>
                  <td>
                    <button type="button" disabled={busy}
                      onClick={() => editSchedule(schedule)}>Sửa</button>
                    <button className="wn-delete" type="button" disabled={busy}
                      onClick={() => deleteSchedule(schedule)}>Xóa</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
