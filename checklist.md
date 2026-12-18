# Checklist Hoàn Thành Đồ Án Microservices (Lab 02 – Lab 05)

- **Sinh viên thực hiện:** Nguyễn Thị Thu Nguyệt
- **MSSV:** `2124110100`
- **Đề tài:** WellNest – Hệ thống Quản lý Phòng khám Đa khoa & Đặt lịch khám
- **Cập nhật lần cuối:** 2026-12-18

---

## Tổng quan theo từng Lab

| Lab | Nội dung chính | Trạng thái tổng thể |
|---|---|---|
| **Lab 02** | Database riêng (MySQL & SQL Server) & RESTful API CRUD cho các Microservices | Đã hoàn thành |
| **Lab 03** | DTO, Validation, Exception Handling, RestClient, CORS & Frontend ReactJS | Đã hoàn thành (còn test E2E luồng đặt lịch) |
| **Lab 04** | `@Async`, cài đặt RabbitMQ & giao tiếp bất đồng bộ qua Message Broker | Đã xong code + unit test; chờ cài Erlang 27 để chạy live |
| **Lab 05** | Hoàn thiện giai đoạn 1, kiểm thử hệ thống, kiểm tra chéo, tài liệu V2 & GitHub | Đang hoàn thiện bước kiểm thử live & kiểm tra chéo |

---

## 1. Các hạng mục ĐÃ HOÀN THÀNH

### Kiến trúc, Backend & Database (Lab 02 – Lab 05)
- [x] Tổ chức 4 Business Microservices Spring Boot 4.2.0 / Java 17 độc lập trong `backend/`:
  - [x] `employee-service` (Port `8081` — MySQL `employee_db`)
  - [x] `appointment-service` (Port `8082` — SQL Server `appointment_db`)
  - [x] `patient-service` (Port `8083` — MySQL `patient_db`)
  - [x] `billing-service` (Port `8084` — SQL Server `billing_db`)
- [x] Mỗi service quản lý Database riêng, dùng 2 hệ quản trị CSDL khác nhau (MySQL + SQL Server), có quan hệ `@ManyToOne` và kiểu `BigDecimal` cho các trường tiền tệ.
- [x] Script SQL khởi tạo & dữ liệu mẫu (`database/01_employee_db.sql` .. `04_billing_db.sql`), đã bổ sung đủ ≥ 5 bản ghi mẫu cho `employees` (6), `employee_schedules` (6), `patients` (6), `clinic_services` (5) và đồng bộ lên DB thực tế.
- [x] Chuẩn hóa Java `record` DTO, Jakarta Validation (`@Valid`, `@NotBlank`, `@NotNull`, `@Positive`, `@PositiveOrZero`, `@Past`, `@Pattern`, ...), và `GlobalExceptionHandler` tập trung (HTTP `400`/`404`/`409`/`500`, không lộ chi tiết nhạy cảm).
- [x] Cấu hình `CorsConfig` tập trung ở cả 4 service (cho phép `http://localhost:5173`, không dùng `@CrossOrigin` rải rác).
- [x] Cấu hình SLF4J / Logback (`logback-spring.xml`) ghi file vào `logs/` ở cả 4 service, không ghi lộ mật khẩu hay biến `.env`.
- [x] Bảo mật biến môi trường: dùng `springboot4-dotenv`, có `.env.example` và loại trừ `.env`, `*.log`, `target/`, `node_modules/` trong `.gitignore`.

### Giao tiếp đồng bộ & bất đồng bộ (Lab 03 – Lab 05)
- [x] Giao tiếp đồng bộ `RestClient` qua cấu hình `application.properties` + xử lý lỗi `404`/`502`/`503` (`HttpClientErrorException.NotFound`, `ResourceAccessException`):
  - [x] `appointment-service` → `employee-service` & `patient-service`
  - [x] `patient-service` → `appointment-service`
  - [x] `billing-service` → `appointment-service` & `patient-service`
- [x] Demo `@EnableAsync` + `@Async` (`AsyncDemoController`) và demo RabbitMQ (`RabbitDemoController`).
- [x] Triển khai RabbitMQ (`TopicExchange: wellnest.appointment.events`, Queue, Binding, Routing Key, Dead-Letter Queue, `JacksonJsonMessageConverter` JSON, `auto-startup`, retry và chống trùng lặp Idempotency) cho 3 quy trình nghiệp vụ liên Microservices:
  - [x] Đặt lịch khám & giữ chỗ ca trực (`appointment.created`)
  - [x] Hủy lịch hẹn & giải phóng chỗ (`appointment.cancelled`)
  - [x] Khám bệnh → tự động chuyển `COMPLETED` & tự động lập hóa đơn `UNPAID` (`medical.record.created`), thanh toán hóa đơn (`clinic.notification.invoice-paid`)
- [x] Tác vụ định kỳ `@Scheduled` (`AppointmentReminderScheduler`) nhắc lịch khám trong 24h tới qua `clinic.notification.reminder`.

### Frontend ReactJS 19 / Vite (Lab 03 & Lab 05)
- [x] Cấu trúc thư mục rõ ràng: `layouts/` (`ClientLayout`, `AdminLayout`), `routes/` (`AppRoutes`), `components/` (`CrudPage`), `services/` (`api.js`, `clinicServices.js`, `authService.js`), `auth/`, `pages/`.
- [x] Giao diện Client (`/`) đặt lịch khám trực tuyến với dữ liệu bác sĩ và ca trực từ Backend.
- [x] Giao diện Admin (`/admin/*`) gồm Dashboard tổng quan, chuông thông báo và 7 trang quản lý CRUD (Nhân viên/Bác sĩ, Ca trực, Bệnh nhân, Lịch hẹn, Hồ sơ khám bệnh, Dịch vụ khám, Hóa đơn & Thanh toán).
- [x] Mock Authentication tập trung tại `frontend/src/services/authService.js` bảo vệ `/admin/*` (Admin & Receptionist).
- [x] Responsive CSS (`@media`) và đã dọn 3 asset mẫu Vite thừa (`hero.png`, `react.svg`, `vite.svg`).

### Kiểm thử & Tài liệu đã hoàn thành tính đến hiện tại
- [x] Chạy Unit Test Maven pass **28/28** tests (`employee-service`: 5, `appointment-service`: 5, `patient-service`: 6, `billing-service`: 12).
- [x] Chạy Frontend `npm run lint` (`0` lỗi) và `npm run build` thành công.
- [x] Kiểm thử API live (REST CRUD, tìm kiếm, validation `400`/`404`, CORS `OPTIONS` trên cả 4 cổng `8081`–`8084`, `RestClient` `/doctor/{id}` & `/patient/{id}`, kiểm tra 8 file log không lộ mật khẩu).
- [x] Cập nhật kết quả đã test live (sheet `CRUD` & các mục không phụ thuộc RabbitMQ trong sheet `Technical`) vào `docs/NguyenThiThuNguyet_2124110100.xlsx`.
- [x] Vẽ sơ đồ kiến trúc (`docs/architecture-diagram.png`) và chèn vào `docs/NguyenThiThuNguyet_MS_V2.docx`.
- [x] Có `README.md`, `docs/ARCHITECTURE.md`, `docs/TEST-PLAN.md`, `docs/WellNest_Microservices.postman_collection.json` (35 requests).

---

## 2. Các hạng mục CHƯA HOÀN THÀNH (Cần làm tiếp)

### Hạ tầng RabbitMQ (Lab 04 – Câu B, C, D)
- [ ] Gỡ Erlang/OTP 29 hiện tại và cài **Erlang/OTP 27.x (64-bit)** tương thích với RabbitMQ 4.2.9.
- [ ] Khởi động dịch vụ `RabbitMQ` (cổng `5672`), kiểm tra `rabbitmqctl status` và truy cập thành công RabbitMQ Management UI tại `http://localhost:15672` (`guest` / `guest`).
- [ ] Khởi động lại 4 backend microservices để kết nối với RabbitMQ và xác nhận các Exchange/Queue/DLQ xuất hiện trên `15672`.

### Kiểm thử live với RabbitMQ & End-to-End (Lab 04 & Lab 05 – Câu F)
- [ ] Gửi 20 request đồng thời bằng Postman (`POST /api/demo/message`) và quan sát `Ready / Unacked / Total / Consumers` trên RabbitMQ Management UI (Lab 04 Câu C.11).
- [ ] Test tạm ngừng Consumer (`RABBITMQ_LISTENER_AUTO_STARTUP=false`) → message chờ trong Queue → bật lại (`true`) → message được xử lý hết (Lab 04 Câu C.12 & Technical #6, #7).
- [ ] Test live Idempotency khi message trùng lặp `appointmentId` (Technical #8).
- [ ] Test live tác vụ định kỳ `@Scheduled` nhắc lịch hẹn `CONFIRMED` trong 24h tới (Technical #9).
- [ ] Test live trường hợp tắt một service phụ thuộc để xác nhận trả về HTTP `503 Service Unavailable` (Technical #11).
- [ ] Test live đăng nhập/đăng xuất Mock Auth trên trình duyệt tại `/login` (Technical #13).
- [ ] Test live đầy đủ **10 kịch bản quy trình nghiệp vụ E2E** trên sheet `Business` (đặt lịch → giữ chỗ → hủy lịch → lập hồ sơ khám → tự động `COMPLETED` + lập hóa đơn `UNPAID` → thanh toán `PAID` → thông báo Admin).
- [ ] Hoàn tất tick `☑` cho các mục còn lại (đang là `☐`) trong `docs/NguyenThiThuNguyet_2124110100.xlsx` và lưu ví dụ Response vào Postman Collection.

### Kiểm tra chéo, GitHub & Nộp bài (Lab 05 – Câu G & H)
- [ ] Thực hiện kiểm tra chéo project của sinh viên cùng nhóm và điền kết quả vào file `HoTenKhongDau_MSSV_HoTenSinhVienKiemTra.xlsx` (từ mẫu `docs/NguyenThiThuNguyet_2124110100_KiemTraCheo_Template.xlsx`).
- [ ] Commit & push toàn bộ các thay đổi còn lại ở local (`database/`, `docs/`, `frontend/`) lên GitHub sau khi test xong E2E (đảm bảo không commit `.env`, `*.log`).
- [ ] Nộp đầy đủ bộ tài liệu lên Google Drive của giảng viên: `NguyenThiThuNguyet_MS_V2.docx`, `NguyenThiThuNguyet_2124110100.xlsx`, file Excel kiểm tra chéo và `WellNest_Microservices.postman_collection.json`.
