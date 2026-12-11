import CrudPage from '../components/CrudPage.jsx'
import { patientService } from '../services/clinicServices'

const genders = [['MALE', 'Nam'], ['FEMALE', 'Nữ'], ['OTHER', 'Khác']]

const fields = [
  { name: 'patientCode', label: 'Mã BN', max: 20 },
  { name: 'fullName', label: 'Họ tên', required: true, max: 120 },
  { name: 'phone', label: 'Điện thoại', required: true, max: 20 },
  { name: 'email', label: 'Email', type: 'email', max: 120 },
  { name: 'dateOfBirth', label: 'Ngày sinh', type: 'date' },
  { name: 'gender', label: 'Giới tính', options: genders, format: v => genders.find(g => g[0] === v)?.[1] ?? '—' },
  { name: 'address', label: 'Địa chỉ', max: 255, table: false },
  { name: 'medicalHistory', label: 'Tiền sử bệnh', type: 'textarea', max: 500, table: false },
  { name: 'active', label: 'Đang hoạt động', type: 'checkbox', format: v => v ? 'Hoạt động' : 'Ngừng' },
]

const toBody = form => ({
  ...form,
  patientCode: form.patientCode || null,
  email: form.email || null,
  dateOfBirth: form.dateOfBirth || null,
  gender: form.gender || null,
})

export default function PatientManagementPage() {
  return <CrudPage title="Quản lý bệnh nhân" service={patientService} fields={fields} toBody={toBody}
    searchPlaceholder="Tìm theo tên, mã, điện thoại…" />
}
