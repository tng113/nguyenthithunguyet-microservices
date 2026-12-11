import CrudPage from '../components/CrudPage.jsx'
import { medicalRecordService } from '../services/clinicServices'

const money = v => v == null ? '—' : Number(v).toLocaleString('vi-VN') + ' đ'

const fields = [
  { name: 'appointmentId', label: 'Mã lịch hẹn', type: 'number', required: true },
  { name: 'patientId', label: 'Mã bệnh nhân', type: 'number', required: true },
  { name: 'doctorId', label: 'Mã bác sĩ', type: 'number', required: true },
  { name: 'symptoms', label: 'Triệu chứng', type: 'textarea', required: true, max: 500 },
  { name: 'diagnosis', label: 'Chẩn đoán', type: 'textarea', required: true, max: 500 },
  { name: 'prescription', label: 'Đơn thuốc', type: 'textarea', max: 1000, table: false },
  { name: 'doctorNotes', label: 'Ghi chú bác sĩ', type: 'textarea', max: 500, table: false },
  { name: 'consultationFee', label: 'Phí khám', type: 'number', format: money },
  { name: 'medicineFee', label: 'Tiền thuốc', type: 'number', format: money },
]

const num = v => (v === '' || v == null ? null : Number(v))
const toBody = f => ({
  ...f,
  appointmentId: num(f.appointmentId),
  patientId: num(f.patientId),
  doctorId: num(f.doctorId),
  consultationFee: num(f.consultationFee),
  medicineFee: num(f.medicineFee),
})

export default function MedicalRecordManagementPage() {
  return <>
    <p className="wn-muted">Khi lưu hồ sơ khám, Patient Service kiểm tra lịch hẹn (RestClient) và gửi sự kiện
      <code> medical.record.created</code> qua RabbitMQ để Billing Service tự động lập hóa đơn.</p>
    <CrudPage title="Hồ sơ khám bệnh" service={medicalRecordService} fields={fields} toBody={toBody} />
  </>
}
