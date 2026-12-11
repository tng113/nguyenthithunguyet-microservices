import CrudPage from '../components/CrudPage.jsx'
import { clinicItemService } from '../services/clinicServices'

const categories = [['CONSULTATION', 'Khám bệnh'], ['LAB', 'Xét nghiệm'], ['IMAGING', 'Chẩn đoán hình ảnh'], ['MEDICINE', 'Thuốc']]
const money = v => v == null ? '—' : Number(v).toLocaleString('vi-VN') + ' đ'

const fields = [
  { name: 'code', label: 'Mã dịch vụ', required: true, max: 30 },
  { name: 'name', label: 'Tên dịch vụ', required: true, max: 150 },
  { name: 'category', label: 'Nhóm', required: true, options: categories, format: v => categories.find(c => c[0] === v)?.[1] ?? v },
  { name: 'unitPrice', label: 'Đơn giá', type: 'number', required: true, format: money },
  { name: 'description', label: 'Mô tả', type: 'textarea', max: 255, table: false },
  { name: 'active', label: 'Đang áp dụng', type: 'checkbox', format: v => v ? 'Áp dụng' : 'Ngừng' },
]

export default function ClinicServiceManagementPage() {
  return <CrudPage title="Danh mục dịch vụ khám" service={clinicItemService} fields={fields}
    toBody={f => ({ ...f, unitPrice: Number(f.unitPrice) })} />
}
