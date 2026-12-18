import { Route, Routes } from 'react-router-dom'
import RequireAuth from '../auth/RequireAuth.jsx'
import AdminLayout from '../layouts/AdminLayout.jsx'
import ClientLayout from '../layouts/ClientLayout.jsx'
import AppointmentManagementPage from '../pages/AppointmentManagementPage.jsx'
import BookingPage from '../pages/BookingPage.jsx'
import ClientDoctorsPage from '../pages/client/ClientDoctorsPage.jsx'
import ClientHistoryPage from '../pages/client/ClientHistoryPage.jsx'
import ClientHomePage from '../pages/client/ClientHomePage.jsx'
import ClientServicesPage from '../pages/client/ClientServicesPage.jsx'
import ClinicServiceManagementPage from '../pages/ClinicServiceManagementPage.jsx'
import DashboardPage from '../pages/DashboardPage.jsx'
import EmployeeManagementPage from '../pages/EmployeeManagementPage.jsx'
import EmployeeScheduleManagementPage from '../pages/EmployeeScheduleManagementPage.jsx'
import InvoiceManagementPage from '../pages/InvoiceManagementPage.jsx'
import LoginPage from '../pages/LoginPage.jsx'
import MedicalRecordManagementPage from '../pages/MedicalRecordManagementPage.jsx'
import PatientManagementPage from '../pages/PatientManagementPage.jsx'

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="login" element={<LoginPage />} />
      <Route element={<ClientLayout />}>
        <Route index element={<ClientHomePage />} />
        <Route path="doctors" element={<ClientDoctorsPage />} />
        <Route path="services" element={<ClientServicesPage />} />
        <Route path="booking" element={<BookingPage />} />
        <Route path="my-appointments" element={<ClientHistoryPage />} />
      </Route>
      <Route path="admin" element={<RequireAuth><AdminLayout /></RequireAuth>}>
        <Route index element={<DashboardPage />} />
        <Route path="appointments" element={<AppointmentManagementPage />} />
        <Route path="patients" element={<PatientManagementPage />} />
        <Route path="medical-records" element={<MedicalRecordManagementPage />} />
        <Route path="invoices" element={<InvoiceManagementPage />} />
        <Route path="clinic-services" element={<ClinicServiceManagementPage />} />
        <Route path="employees" element={<EmployeeManagementPage />} />
        <Route path="employee-schedules" element={<EmployeeScheduleManagementPage />} />
      </Route>
    </Routes>
  )
}
