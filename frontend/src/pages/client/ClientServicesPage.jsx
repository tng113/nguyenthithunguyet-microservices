import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { errorMessage, isCancel } from '../../services/api'
import { clinicItemService } from '../../services/clinicServices'

const categories = [
  ['ALL', 'Tất cả'],
  ['CONSULTATION', 'Khám bệnh'],
  ['LAB', 'Xét nghiệm'],
  ['IMAGING', 'Chẩn đoán hình ảnh'],
  ['PROCEDURE', 'Thủ thuật'],
  ['MEDICINE', 'Thuốc'],
  ['OTHER', 'Khác'],
]

const categoryLabelMap = Object.fromEntries(categories)

export default function ClientServicesPage() {
  const [items, setItems] = useState([])
  const [keyword, setKeyword] = useState('')
  const [category, setCategory] = useState('ALL')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    clinicItemService
      .getAll({ active: true }, { signal: controller.signal })
      .then(data => {
        setItems(data)
        setError('')
        setLoading(false)
      })
      .catch(err => {
        if (!isCancel(err)) {
          setError(errorMessage(err, 'Không tải được danh mục dịch vụ khám.'))
          setLoading(false)
        }
      })

    return () => controller.abort()
  }, [])

  const filtered = useMemo(() => {
    const q = keyword.trim().toLowerCase()
    return items.filter(item => {
      if (category !== 'ALL' && item.category !== category) return false
      if (!q) return true
      return (
        (item.name ?? '').toLowerCase().includes(q) ||
        (item.code ?? '').toLowerCase().includes(q) ||
        (item.description ?? '').toLowerCase().includes(q)
      )
    })
  }, [items, keyword, category])

  return (
    <main className="wn-client-container">
      <header className="wn-page-header">
        <div>
          <h1>Bảng giá dịch vụ khám</h1>
          <p>Thông tin dịch vụ và đơn giá niêm yết công khai từ Billing Service.</p>
        </div>
        <Link className="wn-btn wn-btn-navy" to="/booking">Đặt lịch khám ngay</Link>
      </header>

      <section className="wn-filter-panel">
        <input
          className="wn-filter-input"
          type="search"
          aria-label="Tìm dịch vụ theo tên hoặc mã"
          placeholder="Tìm theo tên dịch vụ, mã dịch vụ hoặc mô tả…"
          value={keyword}
          onChange={e => setKeyword(e.target.value)}
        />
        <div className="wn-filter-bar" role="group" aria-label="Lọc theo nhóm dịch vụ">
          {categories.map(([key, label]) => (
            <button
              type="button"
              key={key}
              className={'wn-pill' + (category === key ? ' active' : '')}
              onClick={() => setCategory(key)}
            >
              {label}
            </button>
          ))}
        </div>
      </section>

      {error && <p className="wn-alert-err" role="alert">{error}</p>}
      {loading && <p className="wn-c-card wn-c-muted">Đang tải danh mục dịch vụ…</p>}

      {!loading && !error && filtered.length === 0 && (
        <p className="wn-c-card wn-c-muted">Không có dịch vụ phù hợp bộ lọc hiện tại.</p>
      )}

      {!loading && filtered.length > 0 && (
        <section className="wn-table-wrap">
          <table className="wn-table">
            <thead>
              <tr>
                <th>Mã dịch vụ</th>
                <th>Tên dịch vụ</th>
                <th>Nhóm</th>
                <th>Mô tả</th>
                <th>Đơn giá</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {filtered.map(item => (
                <tr key={item.id}>
                  <td><code>{item.code}</code></td>
                  <td><strong>{item.name}</strong></td>
                  <td>
                    <span className="wn-badge wn-badge-ok">
                      {categoryLabelMap[item.category] ?? item.category}
                    </span>
                  </td>
                  <td className="wn-c-muted">{item.description || '—'}</td>
                  <td className="wn-price">
                    {Number(item.unitPrice ?? 0).toLocaleString('vi-VN')} đ
                  </td>
                  <td>
                    <Link className="wn-btn wn-btn-outline wn-btn-sm" to="/booking">Đặt lịch</Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </main>
  )
}
