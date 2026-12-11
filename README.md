# WellNest - Hệ thống quản lý phòng khám

## Thông tin sinh viên và đề tài

- **Sinh viên thực hiện:** Nguyễn Thị Thu Nguyệt
- **MSSV:** `2124110100`
- **Đề tài:** WellNest – Hệ thống Quản lý Phòng khám Đa khoa & Đặt lịch khám

Đồ án microservices cho phòng khám đa khoa, gồm bốn dịch vụ Spring Boot, React/Vite, RabbitMQ và MySQL/SQL Server.

## Kiến trúc

| Service | Port | Database | Trách nhiệm |
|---|---:|---|---|
| Employee Service | 8081 | MySQL `employee_db` | Nhân viên, bác sĩ, ca trực, chỗ đặt lịch |
| Appointment Service | 8082 | SQL Server `appointment_db` | Lịch hẹn, thông báo, nhắc lịch |
| Patient Service | 8083 | MySQL `patient_db` | Bệnh nhân, hồ sơ khám |
| Billing Service | 8084 | SQL Server `billing_db` | Dịch vụ phòng khám, hóa đơn, doanh thu |
| Frontend | 5173 | — | Đặt lịch và giao diện quản trị |

Chi tiết API, database, sơ đồ kiến trúc và các luồng sự kiện nằm trong [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Công nghệ sử dụng

- **Backend:** Java 17, Spring Boot 4.2.0, Spring Web, Spring Data JPA, Jakarta Validation, Spring `RestClient`, Spring AMQP (RabbitMQ), SLF4J / Logback, Maven.
- **Database:** MySQL (`employee_db`, `patient_db`) và Microsoft SQL Server (`appointment_db`, `billing_db`).
- **Message Broker:** RabbitMQ (TopicExchange `wellnest.appointment.events`, Dead-Letter Queue, JSON MessageConverter).
- **Frontend:** ReactJS 19, Vite 8, React Router v7, Axios (cấu hình tập trung tại `frontend/src/services/`).

## Các chức năng và quy trình nghiệp vụ đã hoàn thành

- **Giao diện Client (`/`):** Đặt lịch khám bệnh (chọn bệnh nhân, bác sĩ, kiểm tra ca trực theo thời gian thực qua API, gửi yêu cầu đặt lịch).
- **Giao diện Admin (`/admin/*`):**
  - Tổng quan (`DashboardPage`): thống kê lịch hẹn, ca trực bác sĩ, tổng bệnh nhân, doanh thu đã thu và bảng thông báo phòng khám.
  - Quản lý CRUD đầy đủ: Nhân viên/Bác sĩ, Ca trực bác sĩ, Bệnh nhân, Lịch hẹn, Hồ sơ khám bệnh, Danh mục dịch vụ khám, Hóa đơn & Thanh toán/Doanh thu.
- **Quy trình nghiệp vụ liên Microservices (RestClient + RabbitMQ):**
  1. **Đặt lịch & Giữ chỗ ca trực:** `appointment-service` kiểm tra bệnh nhân (`patient-service`) và bác sĩ/ca trực (`employee-service`) bằng `RestClient`, lưu lịch hẹn và phát `appointment.created` -> `employee-service` giữ chỗ ca trực (chống trùng lặp theo `appointmentId`); khi hủy phát `appointment.cancelled` để giải phóng chỗ.
  2. **Khám bệnh & Tự động lập hóa đơn:** `patient-service` kiểm tra lịch hẹn (`appointment-service`) bằng `RestClient`, lưu hồ sơ khám và phát `medical.record.created` -> `appointment-service` cập nhật lịch hẹn sang `COMPLETED`, `billing-service` tự động lập hóa đơn `UNPAID` (chống trùng lặp theo `appointmentId` và ràng buộc `UNIQUE`).
  3. **Thanh toán hóa đơn & Thông báo:** `billing-service` kiểm tra hóa đơn, cập nhật `PAID` và phát thông báo `clinic.notification.invoice-paid` -> `appointment-service` lưu thông báo.
- **Xử lý định kỳ & Idempotency:** `@Scheduled` nhắc lịch khám sắp tới mỗi giờ (`AppointmentReminderScheduler`), chống trùng lặp message qua `appointmentId` + `UNIQUE` constraint + Dead-Letter Queue.

## Tài liệu và kiểm thử đính kèm

- Kiến trúc hệ thống: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
- Tài liệu phân tích & thiết kế (Word): [docs/NguyenThiThuNguyet_MS_V2.docx](docs/NguyenThiThuNguyet_MS_V2.docx)
- Kịch bản kiểm thử: [docs/TEST-PLAN.md](docs/TEST-PLAN.md)
- Postman Collection: [docs/WellNest_Microservices.postman_collection.json](docs/WellNest_Microservices.postman_collection.json)
- Excel tự kiểm thử: [docs/NguyenThiThuNguyet_2124110100.xlsx](docs/NguyenThiThuNguyet_2124110100.xlsx)
- Mẫu Excel kiểm tra chéo: [docs/NguyenThiThuNguyet_2124110100_KiemTraCheo_Template.xlsx](docs/NguyenThiThuNguyet_2124110100_KiemTraCheo_Template.xlsx)

## Yêu cầu

- Java 17 và Maven
- Node.js tương thích với Vite 8
- MySQL và Microsoft SQL Server
- RabbitMQ (mặc định `localhost:5672`)

## Cấu hình và chạy

1. Tạo database theo thứ tự bằng các script trong `database/`: `01_employee_db.sql`, `02_patient_db.sql`, `03_appointment_db.sql`, `04_billing_db.sql`.
   Nếu `appointment_db` đã được tạo từ phiên bản trước, chạy lại `03_appointment_db.sql` để bổ sung cột thời gian còn thiếu; script giữ nguyên các lịch hẹn hiện có.
2. Với từng service backend, sao chép `.env.example` thành `.env`. Cập nhật thông tin tài khoản MySQL/SQL Server trong `.env`; không commit `.env`.
3. Khởi động MySQL, SQL Server và RabbitMQ.
4. Mở một PowerShell terminal cho mỗi service:

   ```powershell
   Set-Location .\backend\employee-service
   mvn spring-boot:run
   ```

   Thực hiện tương tự với `patient-service`, `appointment-service` và `billing-service`. Các service nên được chạy trên các port trong bảng trên.
5. Tạo `frontend/.env` từ `frontend/.env.example`, cài dependencies và chạy Vite:

   ```powershell
   Set-Location .\frontend
   Copy-Item .env.example .env
   npm ci
   npm run dev
   ```

   Mở URL mà Vite in ra (mặc định `http://localhost:5173`).

Nếu đang dùng các port hoặc thông tin kết nối khác, cập nhật biến tương ứng trong file `.env` cục bộ. Không đưa thông tin xác thực thật vào source control.

## Đăng nhập giao diện quản trị (mock)

- URL: `/login`
- Tài khoản 1 (Admin): `admin@wellnest.local` / `admin123`
- Tài khoản 2 (Receptionist): `letan@wellnest.local` / `letan123`

Đây chỉ là xác thực giả lập phía frontend (`frontend/src/services/authService.js`) để minh họa luồng đăng nhập; không bảo vệ API và không phù hợp môi trường production. Đặt lịch khám ở trang chủ không yêu cầu đăng nhập.

## Kiểm thử

Chạy test riêng cho từng backend service:

```powershell
mvn -f .\backend\employee-service\pom.xml test -DforkCount=0
mvn -f .\backend\appointment-service\pom.xml test -DforkCount=0
mvn -f .\backend\patient-service\pom.xml test -DforkCount=0
mvn -f .\backend\billing-service\pom.xml test -DforkCount=0
```

Lint và build frontend:

```powershell
Set-Location .\frontend
npm run lint
npm run build
```

Các kịch bản CRUD, kỹ thuật và nghiệp vụ tham khảo tại [docs/TEST-PLAN.md](docs/TEST-PLAN.md).
