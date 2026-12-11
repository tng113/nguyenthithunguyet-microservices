-- ============================================================
-- WellNest - Employee Service Database (MySQL: employee_db)
-- ============================================================
CREATE DATABASE IF NOT EXISTS employee_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE employee_db;

CREATE TABLE IF NOT EXISTS employees (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  role VARCHAR(30) NOT NULL,
  specialty VARCHAR(100) NULL,
  phone VARCHAR(20) NULL,
  email VARCHAR(120) NULL,
  active TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS employee_schedules (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  employee_id BIGINT NOT NULL,
  work_date DATE NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  max_patients INT NOT NULL,
  CONSTRAINT fk_schedule_employee FOREIGN KEY (employee_id) REFERENCES employees(id),
  CONSTRAINT chk_schedule_time CHECK (end_time > start_time),
  CONSTRAINT chk_schedule_max CHECK (max_patients > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS appointment_reservations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  appointment_id BIGINT NOT NULL,
  patient_id BIGINT NULL,
  doctor_id BIGINT NULL,
  appointment_at DATETIME NULL,
  reason VARCHAR(255) NULL,
  schedule_id BIGINT NULL,
  status VARCHAR(20) NOT NULL,
  rejection_reason VARCHAR(500) NULL,
  received_at DATETIME NOT NULL,
  CONSTRAINT uk_appointment_reservation_appointment UNIQUE (appointment_id),
  CONSTRAINT fk_reservation_schedule FOREIGN KEY (schedule_id) REFERENCES employee_schedules(id)
) ENGINE=InnoDB;

-- Seed sample staff & doctors (only insert if empty)
INSERT INTO employees (full_name, role, specialty, phone, email, active)
SELECT * FROM (
  SELECT 'BS. Nguyễn Minh Khôi', 'DOCTOR', 'Nội tổng quát', '0901000101', 'khoi.nm@wellnest.vn', 1 UNION ALL
  SELECT 'BS. Trần Thảo Vy', 'DOCTOR', 'Tim mạch', '0901000102', 'vy.tt@wellnest.vn', 1 UNION ALL
  SELECT 'BS. Lê Hoàng Nam', 'DOCTOR', 'Nhi khoa', '0901000103', 'nam.lh@wellnest.vn', 1 UNION ALL
  SELECT 'BS. Phạm Lan Anh', 'DOCTOR', 'Da liễu', '0901000104', 'anh.pl@wellnest.vn', 1 UNION ALL
  SELECT 'Nguyễn Thị Thu Nguyệt', 'ADMIN', 'Quản trị hệ thống', '0901000105', 'nguyet.ntt@wellnest.vn', 1 UNION ALL
  SELECT 'Trần Ngọc Mai', 'RECEPTIONIST', 'Tiếp tân', '0901000106', 'mai.tn@wellnest.vn', 1
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM employees LIMIT 1);

-- Seed sample schedules for upcoming days
INSERT INTO employee_schedules (employee_id, work_date, start_time, end_time, max_patients)
SELECT e.id, CURDATE() + INTERVAL 1 DAY, '08:00:00', '11:30:00', 12
FROM employees e
WHERE e.full_name = 'BS. Nguyễn Minh Khôi'
  AND NOT EXISTS (SELECT 1 FROM employee_schedules LIMIT 1);

INSERT INTO employee_schedules (employee_id, work_date, start_time, end_time, max_patients)
SELECT e.id, CURDATE() + INTERVAL 1 DAY, '13:30:00', '17:00:00', 10
FROM employees e
WHERE e.full_name = 'BS. Trần Thảo Vy'
  AND NOT EXISTS (SELECT 1 FROM employee_schedules WHERE start_time = '13:30:00');

INSERT INTO employee_schedules (employee_id, work_date, start_time, end_time, max_patients)
SELECT e.id, CURDATE() + INTERVAL 2 DAY, '08:00:00', '11:30:00', 15
FROM employees e
WHERE e.full_name = 'BS. Lê Hoàng Nam'
  AND NOT EXISTS (SELECT 1 FROM employee_schedules WHERE work_date = CURDATE() + INTERVAL 2 DAY);
