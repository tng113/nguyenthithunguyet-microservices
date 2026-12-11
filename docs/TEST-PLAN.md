# Kịch bản kiểm thử Lab 05

## Chuẩn bị

- Khởi động MySQL, SQL Server và RabbitMQ.
- Khởi động Employee, Patient, Appointment và Billing Service.
- Tạo dữ liệu thử qua các API CRUD; dùng một bệnh nhân đang hoạt động, một bác sĩ đang hoạt động và ca trực còn sức chứa.
- API backend dùng tiền tố `/api`; các cổng mặc định được liệt kê trong [README.md](../README.md).

## CRUD và REST API

| Mã | Phạm vi | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| CRUD-01 | Nhân viên | `POST`, `GET`, `PUT`, `DELETE /api/employees` | Tạo, đọc, cập nhật và xóa nhân viên; dữ liệu phản hồi hợp lệ |
| CRUD-02 | Ca trực | `POST`, `GET`, `PUT`, `DELETE /api/employee-schedules` | CRUD ca trực; bác sĩ và khoảng thời gian được kiểm tra |
| CRUD-03 | Bệnh nhân | `POST`, `GET`, `PUT`, `DELETE /api/patients` | CRUD hồ sơ bệnh nhân, không cho phép dữ liệu bắt buộc rỗng |
| CRUD-04 | Lịch hẹn | `POST`, `GET`, `PUT`, `DELETE /api/appointments` | CRUD lịch hẹn theo trạng thái nghiệp vụ |
| CRUD-05 | Hồ sơ khám | `POST`, `GET`, `PUT`, `DELETE /api/medical-records` | CRUD hồ sơ; liên kết với bệnh nhân và lịch hẹn hợp lệ |
| CRUD-06 | Hóa đơn | `POST`, `GET`, `PUT`, `DELETE /api/invoices` | CRUD hóa đơn; tổng tiền được tính từ các khoản phí và giảm giá |
| CRUD-07 | Danh mục dịch vụ | `POST`, `GET`, `PUT`, `DELETE /api/clinic-services` | CRUD dịch vụ khám và giá |

Các endpoint hỗ trợ lọc/phân trang được kiểm tra thêm với query hợp lệ, trang rỗng và kích thước trang ngoài giới hạn.

## Kỹ thuật và validation

| Mã | Tình huống | Kết quả mong đợi |
|---|---|---|
| TECH-01 | Gửi thiếu trường bắt buộc hoặc sai định dạng | HTTP 400 với thông tin validation |
| TECH-02 | Đọc ID không tồn tại | HTTP 404 |
| TECH-03 | Gửi khoảng giảm giá lớn hơn tổng phí | HTTP 400; hóa đơn không được lưu |
| TECH-04 | Gọi endpoint tìm kiếm/phân trang với filter | Chỉ trả bản ghi khớp filter và metadata phân trang đúng |
| TECH-05 | Tắt một service phụ thuộc rồi gọi thao tác liên service | Trả lỗi dịch vụ phụ thuộc rõ ràng; không báo thành công giả |
| TECH-06 | Kiểm tra log khi tạo/cập nhật dữ liệu | Có log nghiệp vụ, không ghi mật khẩu hay giá trị `.env` |

## Quy trình nghiệp vụ liên service

### Đặt lịch và giữ chỗ ca trực

1. Tạo bệnh nhân, bác sĩ và ca trực hợp lệ.
2. Gửi `POST /api/appointments` với `patientId`, `doctorId`, `appointmentAt` nằm trong ca trực.
3. Xác nhận lịch được tạo ở trạng thái `PENDING`.
4. Đợi RabbitMQ xử lý sự kiện `appointment.created`, rồi kiểm tra `GET /api/appointment-reservations`.
5. Thử đặt ngoài ca trực, với bệnh nhân không hoạt động, hoặc lặp lại lịch cùng bệnh nhân/bác sĩ/giờ; yêu cầu phải bị từ chối.
6. Hủy lịch và xác nhận sự kiện giải phóng chỗ được xử lý.

### Khám bệnh, lập hóa đơn và thanh toán

1. Dùng lịch hẹn hợp lệ và gọi `POST /api/medical-records` với bệnh nhân tương ứng.
2. Xác nhận sự kiện `medical.record.created` cập nhật lịch hẹn sang `COMPLETED` và tạo hóa đơn `UNPAID`.
3. Lặp lại sự kiện hoặc thử tạo hồ sơ/hóa đơn thứ hai cho cùng lịch hẹn; không được tạo bản ghi trùng.
4. Thanh toán qua `POST /api/invoices/{id}/pay`; hóa đơn chuyển sang `PAID`, tổng doanh thu được cập nhật.
5. Thử thanh toán hóa đơn đã thanh toán hoặc đã hủy; yêu cầu phải bị từ chối.

## Kiểm thử giao diện

1. Mở `/admin` khi chưa đăng nhập; trình duyệt phải chuyển đến `/login`.
2. Đăng nhập sai; thông báo lỗi xuất hiện và vẫn ở trang đăng nhập.
3. Đăng nhập bằng tài khoản demo trong README; xác nhận trang quản trị, danh sách và thao tác CRUD hoạt động khi backend khả dụng.
4. Đăng xuất rồi tải lại `/admin`; người dùng phải tiếp tục bị yêu cầu đăng nhập.
5. Mở trang chủ và xác nhận có thể gửi yêu cầu đặt lịch mà không đăng nhập.
