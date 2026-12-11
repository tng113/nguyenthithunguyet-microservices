import { appointmentApi, billingApi, employeeApi, patientApi } from './api'

// Hàm CRUD dùng chung cho một tài nguyên REST
function resource(api, path) {
  return {
    getAll: (params, config) => api.get(path, { params, ...config }).then(r => r.data),
    getById: id => api.get(`${path}/${id}`).then(r => r.data),
    create: body => api.post(path, body).then(r => r.data),
    update: (id, body) => api.put(`${path}/${id}`, body).then(r => r.data),
    remove: id => api.delete(`${path}/${id}`),
  }
}

export const employeeService = resource(employeeApi, '/employees')

export const scheduleService = {
  ...resource(employeeApi, '/employee-schedules'),
  getByDoctor: (doctorId, date, config) =>
    employeeApi.get(`/employee-schedules/doctor/${doctorId}`, { params: { date }, ...config }).then(r => r.data),
}

export const appointmentService = {
  ...resource(appointmentApi, '/appointments'),
  updateStatus: (id, body) => appointmentApi.patch(`/appointments/${id}/status`, body).then(r => r.data),
}

export const notificationService = {
  getRecent: config => appointmentApi.get('/notifications', config).then(r => r.data),
  getUnreadCount: config => appointmentApi.get('/notifications/unread-count', config).then(r => r.data),
  markRead: id => appointmentApi.patch(`/notifications/${id}/read`).then(r => r.data),
  markAllRead: () => appointmentApi.patch('/notifications/read-all').then(r => r.data),
}

export const patientService = resource(patientApi, '/patients')
export const medicalRecordService = resource(patientApi, '/medical-records')
export const clinicItemService = resource(billingApi, '/clinic-services')

export const invoiceService = {
  ...resource(billingApi, '/invoices'),
  pay: (id, body) => billingApi.post(`/invoices/${id}/pay`, body).then(r => r.data),
  cancel: id => billingApi.patch(`/invoices/${id}/cancel`).then(r => r.data),
  summary: () => billingApi.get('/invoices/summary').then(r => r.data),
}
