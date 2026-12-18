import { Link, NavLink, Outlet } from 'react-router-dom'
import '../client.css'

export default function ClientLayout() {
  return (
    <div className="wn-client">
      <header className="wn-client-header">
        <div className="wn-client-header-inner">
          <Link className="wn-client-brand" to="/">
            <span>W</span>
            <div>
              WellNest
              <small>Phòng khám đa khoa</small>
            </div>
          </Link>
          <nav className="wn-client-nav" aria-label="Điều hướng khách hàng">
            <NavLink to="/" end>Trang chủ</NavLink>
            <NavLink to="/doctors">Bác sĩ &amp; Lịch trực</NavLink>
            <NavLink to="/services">Dịch vụ</NavLink>
            <NavLink to="/my-appointments">Tra cứu lịch hẹn</NavLink>
            <NavLink className="wn-nav-cta" to="/booking">Đặt lịch khám</NavLink>
            <Link className="wn-nav-admin" to="/admin">Quản trị</Link>
          </nav>
        </div>
      </header>

      <div className="wn-client-body">
        <Outlet />
      </div>

      <footer className="wn-client-footer">
        <div className="wn-client-footer-inner">
          <div>
            <h3>WellNest — Phòng khám Đa khoa</h3>
            <p>
              Hệ thống đặt lịch khám và chăm sóc sức khỏe đồng bộ dữ liệu theo thời gian thực
              giữa các dịch vụ Nhân sự, Lịch hẹn, Bệnh nhân và Hóa đơn.
            </p>
          </div>
          <div>
            <h3>Thông tin tiếp đón</h3>
            <ul>
              <li>Giờ làm việc: 07:30 – 20:00 (Thứ 2 – Chủ nhật)</li>
              <li>Tổng đài hỗ trợ: 1900 6868</li>
              <li>Địa chỉ: 120 Nguyễn Văn Cừ, TP.HCM</li>
            </ul>
          </div>
          <div>
            <h3>Liên kết nhanh</h3>
            <ul>
              <li><Link to="/">Trang chủ</Link></li>
              <li><Link to="/doctors">Bác sĩ &amp; Lịch trực</Link></li>
              <li><Link to="/services">Bảng giá dịch vụ</Link></li>
              <li><Link to="/booking">Đặt lịch khám trực tuyến</Link></li>
              <li><Link to="/my-appointments">Tra cứu lịch hẹn &amp; hồ sơ</Link></li>
            </ul>
          </div>
        </div>
      </footer>
    </div>
  )
}
