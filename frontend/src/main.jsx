import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import {
  BrowserRouter,
  Link,
  Navigate,
  Route,
  Routes,
} from 'react-router-dom'
import './index.css'
import App from './App.jsx'
import AppointmentManagementPage from './pages/AppointmentManagementPage.jsx'
import EmployeeManagementPage from './pages/EmployeeManagementPage.jsx'
import EmployeeScheduleManagementPage from './pages/EmployeeScheduleManagementPage.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <nav aria-label="Điều hướng chính">
        <Link to="/">Đặt lịch khám</Link>
        {' · '}
        <Link to="/admin">Quản trị</Link>
        {' · '}
        <Link to="/admin/employee-schedules">Ca trực</Link>
        {' · '}
        <Link to="/admin/appointments">Lịch hẹn</Link>
      </nav>

      <Routes>
        <Route path="/" element={<App />} />
        <Route path="/admin" element={<Navigate to="/admin/employees" replace />} />
        <Route path="/admin/employees" element={<EmployeeManagementPage />} />
        <Route path="/admin/employee-schedules" element={<EmployeeScheduleManagementPage />} />
        <Route path="/admin/appointments" element={<AppointmentManagementPage />} />
      </Routes>
    </BrowserRouter>
  </StrictMode>,
)