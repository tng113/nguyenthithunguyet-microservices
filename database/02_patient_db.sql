-- ============================================================
-- WellNest - Patient Service Database (MySQL: patient_db)
-- ============================================================
CREATE DATABASE IF NOT EXISTS patient_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE patient_db;

CREATE TABLE IF NOT EXISTS patients (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_code VARCHAR(20) NOT NULL,
  full_name VARCHAR(120) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  email VARCHAR(120) NULL,
  date_of_birth DATE NULL,
  gender VARCHAR(15) NOT NULL DEFAULT 'OTHER',
  address VARCHAR(255) NULL,
  medical_history VARCHAR(500) NULL,
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_patient_code UNIQUE (patient_code),
  CONSTRAINT uk_patient_phone UNIQUE (phone)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS medical_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  appointment_id BIGINT NOT NULL,
  patient_id BIGINT NOT NULL,
  doctor_id BIGINT NOT NULL,
  symptoms VARCHAR(500) NOT NULL,
  diagnosis VARCHAR(500) NOT NULL,
  prescription VARCHAR(1000) NULL,
  doctor_notes VARCHAR(500) NULL,
  consultation_fee DECIMAL(12,2) NOT NULL DEFAULT 200000.00,
  medicine_fee DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  examined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_medical_record_appointment UNIQUE (appointment_id),
  CONSTRAINT fk_record_patient FOREIGN KEY (patient_id) REFERENCES patients(id)
) ENGINE=InnoDB;

-- Seed sample patients
INSERT INTO patients (patient_code, full_name, phone, email, date_of_birth, gender, address, medical_history, active)
SELECT * FROM (
  SELECT 'BN-0001', 'Nguyễn Văn An', '0912345601', 'an.nv@gmail.com', '1992-05-14', 'MALE', '123 Lê Lợi, Q.1, TP.HCM', 'Không dị ứng thuốc', 1 UNION ALL
  SELECT 'BN-0002', 'Trần Thị Bình', '0912345602', 'binh.tt@gmail.com', '1995-08-22', 'FEMALE', '45 Nguyễn Huệ, Q.1, TP.HCM', 'Dị ứng Penicillin', 1 UNION ALL
  SELECT 'BN-0003', 'Lê Quốc Cường', '0912345603', 'cuong.lq@gmail.com', '1988-11-03', 'MALE', '78 Điện Biên Phủ, Bình Thạnh, TP.HCM', 'Tăng huyết áp nhẹ', 1 UNION ALL
  SELECT 'BN-0004', 'Phạm Minh Châu', '0912345604', 'chau.pm@gmail.com', '2001-02-19', 'FEMALE', '210 Võ Văn Ngân, Thủ Đức, TP.HCM', 'Không có tiền sử đặc biệt', 1
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM patients LIMIT 1);
