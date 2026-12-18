import { useEffect, useMemo, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { errorMessage, isCancel } from '../../services/api'
import {
  appointmentService,
  employeeService,
  invoiceService,
  medicalRecordService,
  patientService,
} from '../../services/clinicServices'

const appointmentStatusMeta = {
  PENDING: ['Chờ xác nhận', 'wn-badge-pending'],
  CONFIRMED: ['Đã xác nhận', 'wn-badge-confirmed'],
  COMPLETED: ['Đã khám', 'wn-badge-completed'],
  CANCELLED: ['Đã hủy', 'wn-badge-cancelled'],
}

const invoiceStatusMeta = {
  UNPAID: ['Chưa thanh toán', 'wn-badge-unpaid'],
  PAID: ['Đã thanh toán', 'wn-badge-paid'],
  CANCELLED: ['Đã hủy', 'wn-badge-cancelled'],
}

const paymentMethodLabels = {
  CASH: 'Tiền mặt',
  BANK_TRANSFER: 'Chuyển khoản',
  CARD: 'Thẻ',
}

function formatDateTime(isoString) {
  if (!isoString) return '—'
  const [d, t] = isoString.split('T')
  const [y, m, day] = d.split('-')
  return `${day}/${m}/${y} ${t ? t.slice(0, 5) : ''}`.trim()
}

export default function ClientHistoryPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const [selectedPatientId, setSelectedPatientId] = useState(() => searchParams.get('patientId') ?? '')
  const [searchText, setSearchText] = useState('')
  const [patients, setPatients] = useState([])
  const [doctors, setDoctors] = useState([])
  const [appointments, setAppointments] = useState([])
  const [records, setRecords] = useState([])
  const [invoices, setInvoices] = useState([])
  const [activeTab, setActiveTab] = useState('appointments')
  const [loadingBase, setLoadingBase] = useState(true)
  const [loadingHistory, setLoadingHistory] = useState(false)
  const [error, setError] = useState('')
  const [actionMessage, setActionMessage] = useState('')
  const [cancellingId, setCancellingId] = useState(null)
  const [reloadTick, setReloadTick] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    const config = { signal: controller.signal }

    Promise.allSettled([
      patientService.getAll({ active: true }, config),
      employeeService.getAll(undefined, config),
    ]).then(([patRes, empRes]) => {
      if (controller.signal.aborted) return
      if (patRes.status === 'fulfilled') setPatients(patRes.value)
      if (empRes.status === 'fulfilled') setDoctors(empRes.value)
      setLoadingBase(false)
    })

    return () => controller.abort()
  }, [])

  useEffect(() => {
    if (!selectedPatientId) return

    const controller = new AbortController()
    const config = { signal: controller.signal }

    Promise.allSettled([
      appointmentService.getAll({ patientId: Number(selectedPatientId) }, config),
      medicalRecordService.getAll({ patientId: Number(selectedPatientId) }, config),
      invoiceService.getAll({ patientId: Number(selectedPatientId) }, config),
    ]).then(([appRes, recRes, invRes]) => {
      if (controller.signal.aborted) return
      const errors = []

      if (appRes.status === 'fulfilled') {
        setAppointments(
          [...appRes.value].sort((a, b) => (b.appointmentAt ?? '').localeCompare(a.appointmentAt ?? ''))
        )
      } else if (!isCancel(appRes.reason)) {
        setAppointments([])
        errors.push('Lịch hẹn')
      }

      if (recRes.status === 'fulfilled') {
        setRecords(
          [...recRes.value].sort((a, b) => (b.examinedAt ?? '').localeCompare(a.examinedAt ?? ''))
        )
      } else if (!isCancel(recRes.reason)) {
        setRecords([])
        errors.push('Hồ sơ khám')
      }

      if (invRes.status === 'fulfilled') {
        setInvoices(
          [...invRes.value].sort((a, b) => (b.createdAt ?? '').localeCompare(a.createdAt ?? ''))
        )
      } else if (!isCancel(invRes.reason)) {
        setInvoices([])
        errors.push('Hóa đơn')
      }

      setError(errors.length ? `Không tải được dữ liệu: ${errors.join(', ')}.` : '')
      setLoadingHistory(false)
    })

    return () => controller.abort()
  }, [selectedPatientId, reloadTick])

  const doctorMap = useMemo(
    () => new Map(doctors.map(d => [d.id, d])),
    [doctors]
  )

  const filteredPatients = useMemo(() => {
    const q = searchText.trim().toLowerCase()
    if (!q) return patients
    return patients.filter(p =>
      (p.fullName ?? '').toLowerCase().includes(q) ||
      (p.phone ?? '').toLowerCase().includes(q) ||
      (p.patientCode ?? '').toLowerCase().includes(q)
    )
  }, [patients, searchText])

  const selectedPatient = useMemo(
    () => patients.find(p => String(p.id) === String(selectedPatientId)) ?? null,
    [patients, selectedPatientId]
  )

  function choosePatient(nextId) {
    setSelectedPatientId(nextId)
    setActionMessage('')
    setError('')
    if (nextId) {
      setLoadingHistory(true)
      setSearchParams({ patientId: nextId })
    } else {
      setLoadingHistory(false)
      setSearchParams({})
    }
  }

  function handleQuickSearch(event) {
    event.preventDefault()
    if (filteredPatients.length > 0) {
      choosePatient(String(filteredPatients[0].id))
    }
  }

  async function cancelAppointment(appointment) {
    if (!window.confirm(`Xác nhận hủy lịch hẹn #${appointment.id}?`)) return
    setCancellingId(appointment.id)
    setActionMessage('')
    setError('')
    try {
      await appointmentService.updateStatus(appointment.id, { status: 'CANCELLED' })
      setActionMessage(`Đã hủy lịch hẹn #${appointment.id}.`)
      setLoadingHistory(true)
      setReloadTick(t => t + 1)
    } catch (err) {
      setError(errorMessage(err, 'Không thể hủy lịch hẹn.'))
    } finally {
      setCancellingId(null)
    }
  }

  const activeAppointmentsCount = appointments.filter(
    a => a.status === 'PENDING' || a.status === 'CONFIRMED'
  ).length
  const unpaidInvoicesCount = invoices.filter(inv => inv.status === 'UNPAID').length

  return (
    <main className="wn-client-container">
      <header className="wn-page-header">
        <div>
          <h1>Tra cứu lịch hẹn &amp; Hồ sơ khám</h1>
          <p>Chọn hồ sơ bệnh nhân hoặc tìm nhanh theo số điện thoại / mã bệnh nhân để xem lịch sử khám và hóa đơn.</p>
        </div>
        <Link className="wn-btn wn-btn-navy" to="/booking">Đặt lịch mới</Link>
      </header>

      <section className="wn-filter-panel">
        <form onSubmit={handleQuickSearch} style={{ display: 'flex', flexWrap: 'wrap', gap: 10, width: '100%' }}>
          <input
            className="wn-filter-input"
            type="search"
            aria-label="Tìm nhanh theo SĐT, mã BN hoặc họ tên"
            placeholder="Nhập SĐT, mã BN (vd: BN-0001) hoặc họ tên…"
            value={searchText}
            onChange={e => setSearchText(e.target.value)}
          />
          <select
            className="wn-filter-input"
            aria-label="Chọn bệnh nhân"
            value={selectedPatientId}
            onChange={e => choosePatient(e.target.value)}
            disabled={loadingBase}
          >
            <option value="">{loadingBase ? 'Đang tải danh sách bệnh nhân…' : '-- Chọn hồ sơ bệnh nhân --'}</option>
            {filteredPatients.map(p => (
              <option key={p.id} value={p.id}>
                {p.patientCode} - {p.fullName} ({p.phone})
              </option>
            ))}
          </select>
          <button type="submit" className="wn-btn wn-btn-navy" disabled={filteredPatients.length === 0}>
            Tra cứu
          </button>
        </form>
      </section>

      {error && <p className="wn-alert-err" role="alert">{error}</p>}
      {actionMessage && <p className="wn-alert-ok" role="status">{actionMessage}</p>}

      {!selectedPatientId ? (
        <section className="wn-c-card">
          <h2>Chưa chọn hồ sơ bệnh nhân</h2>
          <p className="wn-c-muted" style={{ marginTop: 6 }}>
            Vui lòng chọn bệnh nhân ở thanh tra cứu phía trên để xem toàn bộ lịch hẹn, đơn thuốc/hồ sơ khám và hóa đơn.
          </p>
        </section>
      ) : (
        <>
          {selectedPatient && (
            <section className="wn-c-card">
              <div className="wn-c-card-head" style={{ marginBottom: 4 }}>
                <h2>{selectedPatient.fullName} ({selectedPatient.patientCode})</h2>
                <span className="wn-badge wn-badge-ok">Đang hoạt động</span>
              </div>
              <p className="wn-c-muted">
                SĐT: {selectedPatient.phone}
                {selectedPatient.email ? ` • Email: ${selectedPatient.email}` : ''}
                {selectedPatient.address ? ` • Địa chỉ: ${selectedPatient.address}` : ''}
              </p>
            </section>
          )}

          <section className="wn-c-stats">
            <div className="wn-c-stat">
              <span>Tổng lịch hẹn</span>
              <strong>{loadingHistory ? '…' : appointments.length}</strong>
            </div>
            <div className="wn-c-stat">
              <span>Chờ / Đã xác nhận</span>
              <strong>{loadingHistory ? '…' : activeAppointmentsCount}</strong>
            </div>
            <div className="wn-c-stat">
              <span>Hồ sơ khám bệnh</span>
              <strong>{loadingHistory ? '…' : records.length}</strong>
            </div>
            <div className="wn-c-stat">
              <span>Hóa đơn chưa thanh toán</span>
              <strong>{loadingHistory ? '…' : unpaidInvoicesCount}</strong>
            </div>
          </section>

          <div className="wn-tabs" role="tablist" aria-label="Thông tin hồ sơ bệnh nhân">
            <button
              type="button"
              role="tab"
              aria-selected={activeTab === 'appointments'}
              className={'wn-tab' + (activeTab === 'appointments' ? ' active' : '')}
              onClick={() => setActiveTab('appointments')}
            >
              Lịch hẹn ({appointments.length})
            </button>
            <button
              type="button"
              role="tab"
              aria-selected={activeTab === 'records'}
              className={'wn-tab' + (activeTab === 'records' ? ' active' : '')}
              onClick={() => setActiveTab('records')}
            >
              Hồ sơ khám bệnh ({records.length})
            </button>
            <button
              type="button"
              role="tab"
              aria-selected={activeTab === 'invoices'}
              className={'wn-tab' + (activeTab === 'invoices' ? ' active' : '')}
              onClick={() => setActiveTab('invoices')}
            >
              Hóa đơn khám ({invoices.length})
            </button>
          </div>

          {loadingHistory ? (
            <p className="wn-c-card wn-c-muted">Đang tải dữ liệu từ các dịch vụ…</p>
          ) : activeTab === 'appointments' ? (
            appointments.length === 0 ? (
              <p className="wn-c-card wn-c-muted">Bệnh nhân chưa có lịch hẹn nào.</p>
            ) : (
              <section className="wn-table-wrap">
                <table className="wn-table">
                  <thead>
                    <tr>
                      <th>Mã</th>
                      <th>Thời gian khám</th>
                      <th>Bác sĩ</th>
                      <th>Lý do khám</th>
                      <th>Trạng thái</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    {appointments.map(app => {
                      const doc = doctorMap.get(app.doctorId)
                      const [label, badgeClass] = appointmentStatusMeta[app.status] ?? [app.status, 'wn-badge-pending']
                      return (
                        <tr key={app.id}>
                          <td><strong>#{app.id}</strong></td>
                          <td>{formatDateTime(app.appointmentAt)}</td>
                          <td>
                            <strong>{doc?.fullName ?? `Bác sĩ #${app.doctorId}`}</strong>
                            {doc?.specialty && <div className="wn-c-muted">{doc.specialty}</div>}
                          </td>
                          <td className="wn-c-muted">{app.reason || '—'}</td>
                          <td><span className={`wn-badge ${badgeClass}`}>{label}</span></td>
                          <td>
                            {app.status === 'PENDING' && (
                              <button
                                type="button"
                                className="wn-btn wn-btn-danger wn-btn-sm"
                                disabled={cancellingId === app.id}
                                onClick={() => cancelAppointment(app)}
                              >
                                {cancellingId === app.id ? 'Đang hủy…' : 'Hủy lịch'}
                              </button>
                            )}
                          </td>
                        </tr>
                      )
                    })}
                  </tbody>
                </table>
              </section>
            )
          ) : activeTab === 'records' ? (
            records.length === 0 ? (
              <p className="wn-c-card wn-c-muted">Chưa có hồ sơ khám bệnh nào được ghi nhận.</p>
            ) : (
              <section className="wn-grid-2">
                {records.map(rec => {
                  const doc = doctorMap.get(rec.doctorId)
                  return (
                    <article className="wn-c-card" key={rec.id}>
                      <div className="wn-c-card-head">
                        <h3>Hồ sơ #{rec.id} (Lịch hẹn #{rec.appointmentId})</h3>
                        <span className="wn-c-muted">{formatDateTime(rec.examinedAt)}</span>
                      </div>
                      <p className="wn-c-muted" style={{ marginBottom: 8 }}>
                        Bác sĩ khám: <strong>{doc?.fullName ?? `Bác sĩ #${rec.doctorId}`}</strong>
                      </p>
                      <p><strong>Triệu chứng:</strong> {rec.symptoms}</p>
                      <p style={{ marginTop: 4 }}><strong>Chẩn đoán:</strong> {rec.diagnosis}</p>
                      {rec.prescription && (
                        <p style={{ marginTop: 4 }}><strong>Đơn thuốc:</strong> {rec.prescription}</p>
                      )}
                      {rec.doctorNotes && (
                        <p className="wn-c-muted" style={{ marginTop: 6 }}>Ghi chú: {rec.doctorNotes}</p>
                      )}
                    </article>
                  )
                })}
              </section>
            )
          ) : invoices.length === 0 ? (
            <p className="wn-c-card wn-c-muted">Chưa có hóa đơn nào cho bệnh nhân này.</p>
          ) : (
            <section className="wn-table-wrap">
              <table className="wn-table">
                <thead>
                  <tr>
                    <th>Mã hóa đơn</th>
                    <th>Lịch hẹn</th>
                    <th>Chi tiết phí</th>
                    <th>Tổng cộng</th>
                    <th>Thanh toán</th>
                    <th>Trạng thái</th>
                  </tr>
                </thead>
                <tbody>
                  {invoices.map(inv => {
                    const [label, badgeClass] = invoiceStatusMeta[inv.status] ?? [inv.status, 'wn-badge-unpaid']
                    return (
                      <tr key={inv.id}>
                        <td><code>{inv.invoiceCode}</code></td>
                        <td>#{inv.appointmentId}</td>
                        <td className="wn-c-muted">
                          Khám: {Number(inv.consultationFee ?? 0).toLocaleString('vi-VN')}đ •{' '}
                          Thuốc: {Number(inv.medicineFee ?? 0).toLocaleString('vi-VN')}đ •{' '}
                          DV: {Number(inv.serviceFee ?? 0).toLocaleString('vi-VN')}đ
                        </td>
                        <td className="wn-price">
                          {Number(inv.totalAmount ?? 0).toLocaleString('vi-VN')} đ
                        </td>
                        <td className="wn-c-muted">
                          {inv.paymentMethod ? (paymentMethodLabels[inv.paymentMethod] ?? inv.paymentMethod) : '—'}
                        </td>
                        <td><span className={`wn-badge ${badgeClass}`}>{label}</span></td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </section>
          )}
        </>
      )}
    </main>
  )
}
