import '../wellnest-management.css'
import { useCallback, useEffect, useState } from 'react'
import { errorMessage, isCancel } from '../services/api'
import { invoiceService } from '../services/clinicServices'
import { getCurrentUser } from '../services/authService'

const money = v => v == null ? '—' : Number(v).toLocaleString('vi-VN') + ' đ'
const statusLabels = { UNPAID: 'Chờ thanh toán', PAID: 'Đã thanh toán', CANCELLED: 'Đã hủy' }
const methods = [['CASH', 'Tiền mặt'], ['BANK_TRANSFER', 'Chuyển khoản'], ['CARD', 'Thẻ']]

export default function InvoiceManagementPage() {
  const [invoices, setInvoices] = useState(null)
  const [summary, setSummary] = useState(null)
  const [status, setStatus] = useState('')
  const [keyword, setKeyword] = useState('')
  const [method, setMethod] = useState('CASH')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)

  const refresh = useCallback(async () => {
    const params = { status: status || undefined, keyword: keyword.trim() || undefined }
    const [list, sum] = await Promise.all([invoiceService.getAll(params), invoiceService.summary()])
    setInvoices(list)
    setSummary(sum)
  }, [status, keyword])

  useEffect(() => {
    const controller = new AbortController()
    const params = { status: status || undefined, keyword: keyword.trim() || undefined }
    Promise.all([
      invoiceService.getAll(params, { signal: controller.signal }),
      invoiceService.summary(),
    ])
      .then(([list, sum]) => {
        setError('')
        setInvoices(list)
        setSummary(sum)
      })
      .catch(e => {
        if (!isCancel(e)) {
          setError(errorMessage(e, 'Không tải được hóa đơn.'))
        }
      })
    return () => controller.abort()
  }, [status, keyword])

  async function act(label, fn) {
    setBusy(true); setError(''); setNotice('')
    try {
      await fn()
      setNotice(label)
      await refresh()
    } catch (e) {
      setError(errorMessage(e, 'Thao tác thất bại.'))
    } finally { setBusy(false) }
  }

  const user = getCurrentUser()

  return (
    <section className="wn-management">
      <h1>Hóa đơn &amp; thanh toán</h1>
      {summary && <p>
        Tổng hóa đơn: <b>{summary.totalInvoices}</b> ·
        Doanh thu đã thu: <b>{money(summary.totalPaidRevenue)}</b> ·
        Còn phải thu: <b>{money(summary.totalUnpaidAmount)}</b>
      </p>}
      <p>
        <select aria-label="Lọc trạng thái" value={status} onChange={e => setStatus(e.target.value)}>
          <option value="">Tất cả trạng thái</option>
          {Object.entries(statusLabels).map(([v, l]) => <option key={v} value={v}>{l}</option>)}
        </select>{' '}
        <input aria-label="Tìm mã hóa đơn" placeholder="Tìm mã hóa đơn / ghi chú…" value={keyword} onChange={e => setKeyword(e.target.value)} />{' '}
        Thanh toán bằng{' '}
        <select aria-label="Phương thức" value={method} onChange={e => setMethod(e.target.value)}>
          {methods.map(([v, l]) => <option key={v} value={v}>{l}</option>)}
        </select>
      </p>
      {notice && <p role="status">{notice}</p>}
      {error && <p role="alert">{error}</p>}
      {!error && invoices === null && <p>Đang tải…</p>}
      {invoices?.length === 0 && <p>Chưa có hóa đơn. Hóa đơn được tạo tự động khi lập hồ sơ khám.</p>}
      {invoices?.length > 0 && (
        <div className="wn-manage-table" tabIndex={0} role="region" aria-label="Danh sách hóa đơn">
          <table>
            <thead><tr><th>Mã</th><th>Lịch hẹn</th><th>BN</th><th>Phí khám</th><th>Thuốc</th><th>Tổng</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
            <tbody>
              {invoices.map(inv => (
                <tr key={inv.id}>
                  <td>{inv.invoiceCode}</td>
                  <td>#{inv.appointmentId}</td>
                  <td>#{inv.patientId}</td>
                  <td>{money(inv.consultationFee)}</td>
                  <td>{money(inv.medicineFee)}</td>
                  <td><b>{money(inv.totalAmount)}</b></td>
                  <td>{statusLabels[inv.status] ?? inv.status}</td>
                  <td>
                    {inv.status === 'UNPAID' && <>
                      <button type="button" disabled={busy} onClick={() => act('Thanh toán thành công.', () =>
                        invoiceService.pay(inv.id, { paymentMethod: method, note: `Thu ngân: ${user?.fullName ?? 'N/A'}` }))}>Thanh toán</button>
                      <button type="button" disabled={busy} onClick={() => act('Đã hủy hóa đơn.', () => invoiceService.cancel(inv.id))}>Hủy</button>
                    </>}
                    {inv.status !== 'PAID' && <button className="wn-delete" type="button" disabled={busy}
                      onClick={() => window.confirm('Xóa hóa đơn?') && act('Đã xóa hóa đơn.', () => invoiceService.remove(inv.id))}>Xóa</button>}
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
