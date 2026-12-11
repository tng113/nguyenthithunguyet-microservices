# Kiến trúc hệ thống WellNest (Lab 05 - Giai đoạn 1)

## 1. Thông tin chung
- **Đề tài:** WellNest – Hệ thống Quản lý Phòng khám Đa khoa & Đặt lịch khám
- **Sinh viên thực hiện:** Nguyễn Thị Thu Nguyệt – MSSV: `2124110100`
- **Kiến trúc:** Microservices (Spring Boot 4.2.0 / Java 17) + ReactJS (Vite) + RabbitMQ + Multi-DBMS (MySQL & SQL Server)

## 2. Danh sách Business Microservices (4 Services)

| STT | Tên Service | Port | Cơ sở dữ liệu | Chức năng chính |
|---|---|---|---|---|
| 1 | `employee-service` | `8081` | MySQL (`employee_db`) | Quản lý nhân viên, bác sĩ, chuyên khoa, ca trực bác sĩ và giữ chỗ lịch hẹn (`appointment_reservations`) |
| 2 | `appointment-service` | `8082` | SQL Server (`appointment_db`) | Quản lý lịch hẹn khám, kiểm tra điều kiện đặt lịch, lưu thông báo phòng khám (`clinic_notifications`) & tác vụ nhắc lịch |
| 3 | `patient-service` | `8083` | MySQL (`patient_db`) | Quản lý hồ sơ bệnh nhân (`patients`), hồ sơ khám bệnh & đơn thuốc (`medical_records`) |
| 4 | `billing-service` | `8084` | SQL Server (`billing_db`) | Quản lý danh mục dịch vụ khám/thuốc (`clinic_services`), hóa đơn thanh toán (`invoices`), thống kê doanh thu |

## 3. Giao tiếp giữa các Microservices

### 3.1. Giao tiếp đồng bộ (RestClient)
1. `appointment-service` -> `employee-service`: Kiểm tra thông tin bác sĩ hoạt động và ca trực hợp lệ (`GET /api/employees/{id}`, `GET /api/employee-schedules/doctor/{id}?date=...`).
2. `appointment-service` -> `patient-service`: Kiểm tra bệnh nhân tồn tại và đang hoạt động trước khi đặt lịch (`GET /api/patients/{id}`).
3. `patient-service` -> `appointment-service`: Kiểm tra thông tin lịch hẹn hợp lệ trước khi lập hồ sơ khám bệnh & kê đơn (`GET /api/appointments/{id}`).
4. `billing-service` -> `appointment-service` & `patient-service`: Kiểm tra lịch hẹn, bệnh nhân và hồ sơ khám khi lập/thanh toán hóa đơn.

### 3.2. Giao tiếp bất đồng bộ (RabbitMQ - TopicExchange `wellnest.appointment.events`)
1. `appointment.created`: `appointment-service` phát sự kiện khi đặt lịch -> `employee-service` giữ chỗ slot ca trực (`RESERVED`/`REJECTED`, chống trùng lặp theo `appointmentId`) và lưu thông báo xác nhận.
2. `appointment.cancelled`: `appointment-service` phát sự kiện khi hủy lịch -> `employee-service` giải phóng chỗ đã giữ (`CANCELLED`) và ghi thông báo hủy lịch.
3. `medical.record.created`: `patient-service` phát sự kiện khi bác sĩ hoàn tất khám & kê đơn -> `appointment-service` cập nhật trạng thái lịch hẹn sang `COMPLETED`, `billing-service` tự động lập hóa đơn chờ thanh toán (`UNPAID`, chống trùng lặp theo `appointmentId`).
4. `invoice.paid`: `billing-service` phát sự kiện khi thanh toán hóa đơn -> `appointment-service` ghi nhận thông báo xác nhận thanh toán thành công.
5. `notification.reminder`: Tác vụ định kỳ `@Scheduled` gửi thông báo nhắc lịch hẹn / hóa đơn chưa thanh toán.

## 4. Cấu trúc thư mục dự án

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
│       ├── auth/
│       ├── pages/
│       ├── App.jsx
│       ├── WellNest.jsx
│       └── main.jsx
├── database/                    # Script SQL khởi tạo DB và dữ liệu mẫu
├── docs/                        # Tài liệu kiến trúc và kịch bản kiểm thử
├── .gitignore
└── README.md
```

Giao diện quản trị được bảo vệ bằng đăng nhập giả lập lưu trong `sessionStorage`. Cơ chế này chỉ phục vụ demo; API backend hiện không được bảo vệ bởi đăng nhập này.
