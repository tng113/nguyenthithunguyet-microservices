import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { clinicItemService, employeeService, scheduleService } from '../../services/clinicServices'

const steps = [
  {
    num: '1',
    title: 'Chọn chuyên khoa & bác sĩ',
    desc: 'Xem danh sách bác sĩ đang công tác, chuyên khoa và thông tin liên hệ minh bạch.',
  },
  {
    num: '2',
    title: 'Chọn ca trực phù hợp',
    desc: 'Kiểm tra lịch trực theo ngày theo thời gian thực để chọn giờ khám thuận tiện nhất.',
  },
  {
    num: '3',
    title: 'Xác nhận & theo dõi',
    desc: 'Nhận mã lịch hẹn ngay lập tức, tra cứu trạng thái khám, hồ sơ bệnh án và hóa đơn.',
  },
]

const categoryLabels = {
  CONSULTATION: 'Khám bệnh',
  LAB: 'Xét nghiệm',
  IMAGING: 'Chẩn đoán hình ảnh',
  PROCEDURE: 'Thủ thuật',
  MEDICINE: 'Thuốc',
  OTHER: 'Khác',
}

function initials(fullName) {
  if (!fullName) return 'BS'
  const parts = fullName.trim().split(/\s+/)
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase()
  return (parts[parts.length - 2][0] + parts[parts.length - 1][0]).toUpperCase()
}

export default function ClientHomePage() {
  const [doctors, setDoctors] = useState([])
  const [schedules, setSchedules] = useState([])
  const [services, setServices] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const controller = new AbortController()
    const config = { signal: controller.signal }

    Promise.allSettled([
      employeeService.getAll(undefined, config),
      scheduleService.getAll(undefined, config),
      clinicItemService.getAll({ active: true }, config),
    ]).then(([empRes, schRes, svcRes]) => {
      if (controller.signal.aborted) return
      if (empRes.status === 'fulfilled') {
        setDoctors(empRes.value.filter(emp => emp.role === 'DOCTOR' && emp.active))
      }
      if (schRes.status === 'fulfilled') {
        setSchedules(schRes.value)
      }
      if (svcRes.status === 'fulfilled') {
        setServices(svcRes.value)
      }
      setLoading(false)
    })

    return () => controller.abort()
  }, [])

  const todayStr = new Date().toISOString().slice(0, 10)
  const upcomingSchedules = schedules.filter(s => s.workDate >= todayStr)

  const shiftCountByDoctor = new Map()
  for (const s of upcomingSchedules) {
    const docId = s.employee?.id
    if (docId) shiftCountByDoctor.set(docId, (shiftCountByDoctor.get(docId) ?? 0) + 1)
  }

  return (
    <main className="wn-client-container">
      <section className="wn-hero">
        <div>
          <span className="wn-hero-badge">Phòng khám Đa khoa WellNest</span>
          <h1>Chăm sóc sức khỏe chủ động, đặt lịch khám nhanh chóng</h1>
          <p>
            Tra cứu lịch trực bác sĩ theo thời gian thực, xem bảng giá dịch vụ minh bạch và
            theo dõi toàn bộ lịch hẹn, hồ sơ khám bệnh trực tuyến.
          </p>
          <div className="wn-hero-actions">
            <Link className="wn-btn wn-btn-mint" to="/booking">Đặt lịch khám ngay</Link>
            <Link className="wn-btn wn-btn-ghost" to="/my-appointments">Tra cứu lịch hẹn</Link>
          </div>
        </div>

        <div className="wn-hero-kpis">
          <div className="wn-hero-kpi">
            <span>Bác sĩ đang công tác</span>
            <strong>{loading ? '…' : doctors.length}</strong>
          </div>
          <div className="wn-hero-kpi">
            <span>Ca trực sắp tới</span>
            <strong>{loading ? '…' : upcomingSchedules.length}</strong>
          </div>
          <div className="wn-hero-kpi">
            <span>Dịch vụ phòng khám</span>
            <strong>{loading ? '…' : services.length}</strong>
          </div>
          <div className="wn-hero-kpi">
            <span>Giờ tiếp đón</span>
            <strong>07:30–20:00</strong>
          </div>
        </div>
      </section>

      <section className="wn-section">
        <div className="wn-section-head">
          <div>
            <h2>Quy trình đặt lịch 3 bước</h2>
            <p>Đơn giản, đồng bộ trực tiếp với ca trực bác sĩ và hồ sơ phòng khám.</p>
          </div>
        </div>
        <div className="wn-grid-3">
          {steps.map(step => (
            <article className="wn-c-card" key={step.num}>
              <span className="wn-step-num">{step.num}</span>
              <h3>{step.title}</h3>
              <p className="wn-c-muted" style={{ marginTop: 6 }}>{step.desc}</p>
            </article>
          ))}
        </div>
      </section>

      <section className="wn-section">
        <div className="wn-section-head">
          <div>
            <h2>Đội ngũ bác sĩ nổi bật</h2>
            <p>Chọn bác sĩ phù hợp chuyên khoa để đặt lịch trực tuyến.</p>
          </div>
          <Link className="wn-btn wn-btn-outline wn-btn-sm" to="/doctors">Xem tất cả bác sĩ →</Link>
        </div>

        {loading ? (
          <p className="wn-c-card wn-c-muted">Đang tải danh sách bác sĩ…</p>
        ) : doctors.length === 0 ? (
          <p className="wn-c-card wn-c-muted">Chưa có dữ liệu bác sĩ hoạt động.</p>
        ) : (
          <div className="wn-grid-4">
            {doctors.slice(0, 4).map(doc => (
              <article className="wn-doc-card" key={doc.id}>
                <div className="wn-doc-top">
                  <span className="wn-avatar">{initials(doc.fullName)}</span>
                  <div className="wn-doc-meta">
                    <strong>{doc.fullName}</strong>
                    <span>{doc.specialty || 'Đa khoa'}</span>
                  </div>
                </div>
                <p className="wn-c-muted">
                  Ca trực sắp tới: <strong>{shiftCountByDoctor.get(doc.id) ?? 0}</strong> ca
                </p>
                <div className="wn-doc-actions">
                  <Link className="wn-btn wn-btn-navy wn-btn-sm" to={`/booking?doctorId=${doc.id}`}>
                    Đặt lịch ngay
                  </Link>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>

      <section className="wn-section">
        <div className="wn-section-head">
          <div>
            <h2>Dịch vụ &amp; Chi phí tham khảo</h2>
            <p>Niêm yết công khai từ hệ thống quản lý dịch vụ phòng khám.</p>
          </div>
          <Link className="wn-btn wn-btn-outline wn-btn-sm" to="/services">Xem toàn bộ bảng giá →</Link>
        </div>

        {loading ? (
          <p className="wn-c-card wn-c-muted">Đang tải bảng giá dịch vụ…</p>
        ) : services.length === 0 ? (
          <p className="wn-c-card wn-c-muted">Chưa có dịch vụ khả dụng.</p>
        ) : (
          <div className="wn-grid-3">
            {services.slice(0, 6).map(item => (
              <article className="wn-c-card" key={item.id}>
                <div className="wn-c-card-head">
                  <span className="wn-badge wn-badge-ok">
                    {categoryLabels[item.category] ?? item.category}
                  </span>
                  <span className="wn-price">
                    {Number(item.unitPrice ?? 0).toLocaleString('vi-VN')} đ
                  </span>
                </div>
                <h3>{item.name}</h3>
                <p className="wn-c-muted" style={{ marginTop: 6 }}>
                  {item.description || 'Dịch vụ khám và chăm sóc tại WellNest.'}
                </p>
              </article>
            ))}
          </div>
        )}
      </section>
    </main>
  )
}
