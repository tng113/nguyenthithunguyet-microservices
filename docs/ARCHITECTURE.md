# Kiến trúc hệ thống WellNest (Lab 05)

## 1. Thông tin chung
- **Đề tài:** WellNest – Hệ thống Quản lý Phòng khám Đa khoa & Đặt lịch khám
- **Sinh viên thực hiện:** Nguyễn Thị Thu Nguyệt – MSSV: `2124110100`
- **Kiến trúc:** Microservices (Spring Boot 4.2.0 / Java 17) + ReactJS 19 (Vite) + RabbitMQ + Multi-DBMS (MySQL & SQL Server)

## 2. Danh sách Business Microservices (4 Services)

| STT | Tên Service | Port | Cơ sở dữ liệu | Chức năng chính |
|---|---|---|---|---|
| 1 | `employee-service` | `8081` | MySQL (`employee_db`) | Quản lý nhân viên, bác sĩ, chuyên khoa, ca trực bác sĩ và giữ chỗ lịch hẹn (`appointment_reservations`) |
| 2 | `appointment-service` | `8082` | SQL Server (`appointment_db`) | Quản lý lịch hẹn khám, kiểm tra điều kiện đặt lịch, lưu thông báo phòng khám (`clinic_notifications`) & tác vụ nhắc lịch |
| 3 | `patient-service` | `8083` | MySQL (`patient_db`) | Quản lý hồ sơ bệnh nhân (`patients`), hồ sơ khám bệnh & đơn thuốc (`medical_records`) |
| 4 | `billing-service` | `8084` | SQL Server (`billing_db`) | Quản lý danh mục dịch vụ khám/thuốc (`clinic_services`), hóa đơn thanh toán (`invoices`), thống kê doanh thu |

## 3. Sơ đồ kiến trúc tổng thể

```mermaid
flowchart TB
    FE["Frontend - ReactJS (Port 5173)<br/>Client (/) & Admin (/admin/*)<br/>Axios tập trung (src/services/)"]

    EMP["employee-service<br/>Spring Boot :8081"]
    APP["appointment-service<br/>Spring Boot :8082"]
    PAT["patient-service<br/>Spring Boot :8083"]
    BIL["billing-service<br/>Spring Boot :8084"]

    DB1[("MySQL<br/>employee_db")]
    DB2[("SQL Server<br/>appointment_db")]
    DB3[("MySQL<br/>patient_db")]
    DB4[("SQL Server<br/>billing_db")]

    MQ["RabbitMQ<br/>TopicExchange: wellnest.appointment.events<br/>+ Dead-Letter Queue"]

    FE -->|REST / Axios| EMP
    FE -->|REST / Axios| APP
    FE -->|REST / Axios| PAT
    FE -->|REST / Axios| BIL

    APP -->|RestClient| EMP
    APP -->|RestClient| PAT
    PAT -->|RestClient| APP
    BIL -->|RestClient| APP
    BIL -->|RestClient| PAT

    EMP --- DB1
    APP --- DB2
    PAT --- DB3
    BIL --- DB4

    APP -.->|appointment.created / cancelled / clinic.notification.*| MQ
    PAT -.->|medical.record.created| MQ
    BIL -.->|clinic.notification.invoice-created / invoice-paid| MQ
    MQ -.->|Consume + Idempotent| EMP
    MQ -.->|Consume + Idempotent| APP
    MQ -.->|Consume + Idempotent| BIL
```

## 4. Giao tiếp giữa các Microservices

### 4.1. Giao tiếp đồng bộ (RestClient)
1. `appointment-service` -> `employee-service`: Kiểm tra thông tin bác sĩ hoạt động và ca trực hợp lệ (`GET /api/employees/{id}`, `GET /api/employee-schedules/doctor/{id}?date=...`).
2. `appointment-service` -> `patient-service`: Kiểm tra bệnh nhân tồn tại và đang hoạt động trước khi đặt lịch (`GET /api/patients/{id}`).
3. `patient-service` -> `appointment-service`: Kiểm tra thông tin lịch hẹn hợp lệ trước khi lập hồ sơ khám bệnh & kê đơn (`GET /api/appointments/{id}`).
4. `billing-service` -> `appointment-service` & `patient-service`: Kiểm tra lịch hẹn, bệnh nhân khi lập hóa đơn qua API (`GET /api/appointments/{id}`, `GET /api/patients/{id}`).

### 4.2. Giao tiếp bất đồng bộ (RabbitMQ - TopicExchange `wellnest.appointment.events`)
1. `appointment.created`: `appointment-service` phát sự kiện khi đặt lịch -> `employee-service` giữ chỗ slot ca trực (`RESERVED`/`REJECTED`, chống trùng lặp theo `appointmentId`).
2. `appointment.cancelled`: `appointment-service` phát sự kiện khi hủy lịch -> `employee-service` giải phóng chỗ đã giữ (`CANCELLED`).
3. `medical.record.created`: `patient-service` phát sự kiện khi bác sĩ hoàn tất khám & kê đơn -> `appointment-service` cập nhật trạng thái lịch hẹn sang `COMPLETED`, `billing-service` (`MedicalRecordEventConsumer`) tự động lập hóa đơn chờ thanh toán (`UNPAID`, chống trùng lặp theo `appointmentId` và ràng buộc `UNIQUE uk_invoice_appointment`).
4. `clinic.notification.*` (1 đoạn suffix sau dấu chấm):
   - `clinic.notification.booked`: Thông báo đặt lịch mới (`appointment-service`).
   - `clinic.notification.cancelled`: Thông báo hủy lịch hẹn (`appointment-service`).
   - `clinic.notification.reminder`: Tác vụ định kỳ `@Scheduled` nhắc lịch khám sắp tới trong 24h (`appointment-service`).
   - `clinic.notification.invoice-created`: Thông báo đã lập hóa đơn mới (`billing-service`).
   - `clinic.notification.invoice-paid`: Thông báo đã thanh toán hóa đơn (`billing-service`).
   Tất cả được `appointment-service` lắng nghe tại `clinic.notification.queue` và lưu vào bảng `clinic_notifications`.

## 5. Cấu trúc thư mục dự án

```text
nguyenthithunguyet-microservices/
├── backend/
│   ├── employee-service/        # Port 8081 - MySQL (employee_db)
│   ├── appointment-service/     # Port 8082 - SQL Server (appointment_db)
│   ├── patient-service/         # Port 8083 - MySQL (patient_db)
│   └── billing-service/         # Port 8084 - SQL Server (billing_db)
├── frontend/                    # ReactJS + Vite (Port 5173)
│   └── src/
│       ├── assets/
│       ├── auth/                # AuthContext, RequireAuth, useAuth
│       ├── components/          # CrudPage tái sử dụng
│       ├── layouts/             # AdminLayout, ClientLayout
│       ├── pages/               # Booking, Dashboard & 7 trang quản lý CRUD
│       ├── routes/              # AppRoutes
│       ├── services/            # api.js, clinicServices.js, authService.js (Mock Auth)
│       ├── App.jsx
│       └── main.jsx
├── database/                    # Script SQL khởi tạo DB và dữ liệu mẫu
├── docs/                        # Tài liệu kiến trúc, Postman, Excel kiểm thử, Word
├── .gitignore
└── README.md
```

Giao diện quản trị được bảo vệ bằng đăng nhập giả lập (`frontend/src/services/authService.js`) lưu trong `sessionStorage`. Cơ chế này chỉ phục vụ demo ở Giai đoạn 1; API backend hiện chưa áp dụng Spring Security / JWT.
