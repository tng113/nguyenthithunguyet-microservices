# WellNest - Hệ thống quản lý phòng khám

Đồ án microservices cho phòng khám đa khoa, gồm bốn dịch vụ Spring Boot, React/Vite, RabbitMQ và MySQL/SQL Server.

## Kiến trúc

| Service | Port | Database | Trách nhiệm |
|---|---:|---|---|
| Employee Service | 8081 | MySQL `employee_db` | Nhân viên, bác sĩ, ca trực, chỗ đặt lịch |
| Appointment Service | 8082 | SQL Server `appointment_db` | Lịch hẹn, thông báo, nhắc lịch |
| Patient Service | 8083 | MySQL `patient_db` | Bệnh nhân, hồ sơ khám |
| Billing Service | 8084 | SQL Server `billing_db` | Dịch vụ phòng khám, hóa đơn, doanh thu |
| Frontend | 5173 | — | Đặt lịch và giao diện quản trị |

Chi tiết API, database và các luồng sự kiện nằm trong [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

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
- Email: `admin@wellnest.local`
- Mật khẩu: `admin123`

Đây chỉ là xác thực giả lập phía frontend để minh họa luồng đăng nhập; không bảo vệ API và không phù hợp môi trường production. Đặt lịch khám ở trang chủ không yêu cầu đăng nhập.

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
