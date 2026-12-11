import '../wellnest-management.css'
import { useEffect, useState } from 'react'
import { errorMessage, isCancel } from '../services/api'
import { employeeService } from '../services/clinicServices'

const emptyForm = { fullName: '', role: 'DOCTOR', specialty: '', active: true }

export default function EmployeeManagementPage() {
  const [employees, setEmployees] = useState(null)
  const [keyword, setKeyword] = useState('')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState(null)
  const [busy, setBusy] = useState(false)

  function editEmployee(employee) {
    setError('')
    setNotice('')
    setEditingId(employee.id)
    setForm({
      fullName: employee.fullName,
      role: employee.role,
      specialty: employee.specialty ?? '',
      active: employee.active,
    })
  }

  function resetForm() {
    setEditingId(null)
    setForm(emptyForm)
  }

  async function saveEmployee(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    setNotice('')

    try {
      if (editingId === null) {
        const data = await employeeService.create(form)
        setEmployees(current => [...current, data])
        setNotice('Thêm nhân viên thành công.')
      } else {
        const data = await employeeService.update(editingId, form)
        setEmployees(current => current.map(employee =>
          employee.id === editingId ? data : employee
        ))
        setNotice('Cập nhật nhân viên thành công.')
      }

      resetForm()
    } catch (err) {
      setError(errorMessage(err, 'Không lưu được thông tin nhân viên.'))
    } finally {
      setBusy(false)
    }
  }

  async function deleteEmployee(employee) {
    if (!window.confirm(`Xóa nhân viên #${employee.id}?`)) return
    setBusy(true)
    setError('')
    setNotice('')

    try {
      await employeeService.remove(employee.id)
      setEmployees(current => current.filter(item => item.id !== employee.id))
      if (editingId === employee.id) {
        resetForm()
      }
      setNotice('Đã xóa nhân viên.')
    } catch (err) {
      setError(errorMessage(err, 'Không xóa được nhân viên.'))
    } finally {
      setBusy(false)
    }
  }

  useEffect(() => {
    const controller = new AbortController()

    employeeService.getAll(undefined, { signal: controller.signal })
      .then(data => setEmployees(data))
      .catch(err => {
        if (!isCancel(err)) {
          setError(errorMessage(err, 'Không tải được danh sách nhân viên.'))
        }
      })

    return () => controller.abort()
  }, [])

  const q = keyword.trim().toLowerCase()
  const visible = (employees ?? []).filter(emp => !q
    || emp.fullName.toLowerCase().includes(q)
    || (emp.role ?? '').toLowerCase().includes(q)
    || (emp.specialty ?? '').toLowerCase().includes(q))

  return (
    <section className="wn-management">
      <h1>Quản lý nhân viên</h1>

      <form onSubmit={saveEmployee}>
        <fieldset disabled={busy || employees === null}>
          <legend>{editingId === null ? 'Thêm nhân viên' : 'Sửa nhân viên'}</legend>

          <label>
            Họ tên{' '}
            <input required maxLength={120} value={form.fullName}
              onChange={e => setForm({ ...form, fullName: e.target.value })} />
          </label>

          <label>
            Vai trò{' '}
            <input required maxLength={30} value={form.role}
              onChange={e => setForm({ ...form, role: e.target.value })} />
          </label>

          <label>
            Chuyên khoa{' '}
            <input maxLength={100} value={form.specialty}
              onChange={e => setForm({ ...form, specialty: e.target.value })} />
          </label>

          <label>
            <input type="checkbox" checked={form.active}
              onChange={e => setForm({ ...form, active: e.target.checked })} />
            Đang hoạt động
          </label>

          <button type="submit">{editingId === null ? 'Thêm' : 'Lưu thay đổi'}</button>
          {editingId !== null && (
            <button type="button" onClick={resetForm}>Hủy sửa</button>
          )}
        </fieldset>
      </form>

      {notice && <p role="status">{notice}</p>}
      {error && <p role="alert">{error}</p>}
      <p><input aria-label="Tìm nhân viên" placeholder="Tìm theo tên, vai trò, chuyên khoa…" value={keyword} onChange={e => setKeyword(e.target.value)} /></p>
      {!error && employees === null && <p>Đang tải danh sách…</p>}
      {employees?.length === 0 && <p>Chưa có nhân viên.</p>}

      {visible.length > 0 && (
        <div className="wn-manage-table" tabIndex={0} role="region" aria-label="Danh sách">
          <table>
            <thead>
              <tr>
                <th scope="col">ID</th>
                <th scope="col">Họ tên</th>
                <th scope="col">Vai trò</th>
                <th scope="col">Chuyên khoa</th>
                <th scope="col">Trạng thái</th>
                <th scope="col">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {visible.map(employee => (
                <tr key={employee.id}>
                  <td>{employee.id}</td>
                  <td>{employee.fullName}</td>
                  <td>{employee.role === 'DOCTOR' ? 'Bác sĩ' : employee.role}</td>
                  <td>{employee.specialty || '—'}</td>
                  <td><span className="wn-status" data-status={employee.active ? 'active' : 'inactive'}>{employee.active ? 'Đang hoạt động' : 'Ngừng hoạt động'}</span></td>
                  <td>
                    <button type="button" disabled={busy} onClick={() => editEmployee(employee)}>
                      Sửa
                    </button>
                    <button className="wn-delete" type="button" disabled={busy} onClick={() => deleteEmployee(employee)}>
                      Xóa
                    </button>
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
