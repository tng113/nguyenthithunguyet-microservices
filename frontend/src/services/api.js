import axios from 'axios'

// Cấu hình tập trung địa chỉ các Microservices (đọc từ .env)
const create = baseURL => axios.create({ baseURL, timeout: 10000 })

export const employeeApi = create(import.meta.env.VITE_EMPLOYEE_API_URL)
export const appointmentApi = create(import.meta.env.VITE_APPOINTMENT_API_URL)
export const patientApi = create(import.meta.env.VITE_PATIENT_API_URL)
export const billingApi = create(import.meta.env.VITE_BILLING_API_URL)

export const isCancel = axios.isCancel

/** Lấy thông báo lỗi thân thiện từ response của Backend */
export function errorMessage(error, fallback) {
  const data = error?.response?.data
  if (data?.errors && typeof data.errors === 'object') {
    return `${data.message ?? 'Dữ liệu không hợp lệ'}: ${Object.values(data.errors).join('; ')}`
  }
  if (!error?.response) return 'Không thể kết nối đến Service. Vui lòng kiểm tra Backend.'
  return data?.message ?? fallback
}
