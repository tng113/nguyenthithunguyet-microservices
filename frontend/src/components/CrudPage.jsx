import '../wellnest-management.css'
import { useEffect, useState } from 'react'
import { errorMessage, isCancel } from '../services/api'

/**
 * Component CRUD tái sử dụng: danh sách + tìm kiếm + form thêm/sửa + xóa.
 * fields: [{ name, label, type?, required?, options?, max?, table? , format? }]
 */
export default function CrudPage({ title, service, fields, toForm, toBody, searchPlaceholder = 'Tìm kiếm…' }) {
  const empty = Object.fromEntries(fields.map(f => [f.name, f.type === 'checkbox' ? true : (f.default ?? '')]))
  const [items, setItems] = useState(null)
  const [form, setForm] = useState(empty)
  const [editingId, setEditingId] = useState(null)
  const [keyword, setKeyword] = useState('')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    const controller = new AbortController()
    service.getAll(undefined, { signal: controller.signal })
      .then(setItems)
      .catch(e => { if (!isCancel(e)) setError(errorMessage(e, `Không tải được ${title.toLowerCase()}.`)) })
    return () => controller.abort()
  }, [service, title])

  function reset() { setEditingId(null); setForm(empty) }

  async function save(event) {
    event.preventDefault()
    setBusy(true); setError(''); setNotice('')
    try {
      const body = toBody ? toBody(form) : form
      if (editingId === null) {
        const created = await service.create(body)
        setItems(current => [...current, created])
        setNotice('Thêm mới thành công.')
      } else {
        const updated = await service.update(editingId, body)
        setItems(current => current.map(i => i.id === editingId ? updated : i))
        setNotice('Cập nhật thành công.')
      }
      reset()
    } catch (e) {
      setError(errorMessage(e, 'Không lưu được dữ liệu.'))
    } finally { setBusy(false) }
  }

  async function remove(item) {
    if (!window.confirm(`Xóa bản ghi #${item.id}?`)) return
    setBusy(true); setError(''); setNotice('')
    try {
      await service.remove(item.id)
      setItems(current => current.filter(i => i.id !== item.id))
      if (editingId === item.id) reset()
      setNotice('Đã xóa.')
    } catch (e) {
      setError(errorMessage(e, 'Không xóa được dữ liệu.'))
    } finally { setBusy(false) }
  }

  const tableFields = fields.filter(f => f.table !== false)
  const q = keyword.trim().toLowerCase()
  const visible = (items ?? []).filter(item => !q ||
    tableFields.some(f => String(item[f.name] ?? '').toLowerCase().includes(q)))

  return (
    <section className="wn-management">
      <h1>{title}</h1>
      <form onSubmit={save}>
        <fieldset disabled={busy || items === null}>
          <legend>{editingId === null ? 'Thêm mới' : `Sửa #${editingId}`}</legend>
          {fields.map(f => (
            <label key={f.name}>
              {f.type === 'checkbox'
                ? <><input type="checkbox" checked={!!form[f.name]} onChange={e => setForm({ ...form, [f.name]: e.target.checked })} /> {f.label}</>
                : <>{f.label}{f.required && ' *'}{' '}
                  {f.options
                    ? <select required={f.required} value={form[f.name]} onChange={e => setForm({ ...form, [f.name]: e.target.value })}>
                        <option value="">-- Chọn --</option>
                        {f.options.map(([v, l]) => <option key={v} value={v}>{l}</option>)}
                      </select>
                    : f.type === 'textarea'
                      ? <textarea maxLength={f.max} required={f.required} value={form[f.name]} onChange={e => setForm({ ...form, [f.name]: e.target.value })} />
                      : <input type={f.type ?? 'text'} min={f.type === 'number' ? 0 : undefined} maxLength={f.max}
                          required={f.required} value={form[f.name]} onChange={e => setForm({ ...form, [f.name]: e.target.value })} />}
                </>}
            </label>
          ))}
          <button type="submit">{busy ? 'Đang lưu…' : editingId === null ? 'Thêm' : 'Lưu thay đổi'}</button>
          {editingId !== null && <button type="button" onClick={reset}>Hủy sửa</button>}
        </fieldset>
      </form>

      {notice && <p role="status">{notice}</p>}
      {error && <p role="alert">{error}</p>}
      <p><input aria-label="Tìm kiếm" placeholder={searchPlaceholder} value={keyword} onChange={e => setKeyword(e.target.value)} /></p>
      {!error && items === null && <p>Đang tải danh sách…</p>}
      {items?.length === 0 && <p>Chưa có dữ liệu.</p>}
      {visible.length > 0 && (
        <div className="wn-manage-table" tabIndex={0} role="region" aria-label="Danh sách">
          <table>
            <thead><tr><th>ID</th>{tableFields.map(f => <th key={f.name}>{f.label}</th>)}<th>Thao tác</th></tr></thead>
            <tbody>
              {visible.map(item => (
                <tr key={item.id}>
                  <td>{item.id}</td>
                  {tableFields.map(f => <td key={f.name}>{f.format ? f.format(item[f.name], item) : String(item[f.name] ?? '—')}</td>)}
                  <td>
                    <button type="button" disabled={busy} onClick={() => { setEditingId(item.id); setForm(toForm ? toForm(item) : Object.fromEntries(Object.keys(empty).map(k => [k, item[k] ?? empty[k]]))) }}>Sửa</button>
                    <button className="wn-delete" type="button" disabled={busy} onClick={() => remove(item)}>Xóa</button>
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
