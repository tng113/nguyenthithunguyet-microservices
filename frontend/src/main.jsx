import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import './index.css'
import App from './App.jsx'
import AppointmentManagementPage from './pages/AppointmentManagementPage.jsx'
import EmployeeManagementPage from './pages/EmployeeManagementPage.jsx'
import EmployeeScheduleManagementPage from './pages/EmployeeScheduleManagementPage.jsx'
import { AdminLayout, ClientLayout, Dashboard } from './WellNest.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <Routes>
        <Route element={<ClientLayout />}><Route index element={<App />} /></Route>
        <Route path="admin" element={<AdminLayout />}>
          <Route index element={<Dashboard />} />
          <Route path="employees" element={<EmployeeManagementPage />} />
          <Route path="employee-schedules" element={<EmployeeScheduleManagementPage />} />
          <Route path="appointments" element={<AppointmentManagementPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  </StrictMode>,
)
