-- ============================================================
-- WellNest - Billing Service Database (SQL Server: billing_db)
-- ============================================================
IF DB_ID('billing_db') IS NULL
BEGIN
    CREATE DATABASE billing_db;
END
GO

USE billing_db;
GO

IF OBJECT_ID('dbo.clinic_services', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.clinic_services (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        code VARCHAR(30) NOT NULL,
        name NVARCHAR(150) NOT NULL,
        category VARCHAR(30) NOT NULL,
        unit_price DECIMAL(12,2) NOT NULL,
        description NVARCHAR(255) NULL,
        active BIT NOT NULL DEFAULT 1,
        CONSTRAINT uk_clinic_service_code UNIQUE (code)
    );
END
GO

IF OBJECT_ID('dbo.invoices', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.invoices (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        invoice_code VARCHAR(30) NOT NULL,
        appointment_id BIGINT NOT NULL,
        patient_id BIGINT NOT NULL,
        doctor_id BIGINT NOT NULL,
        consultation_fee DECIMAL(12,2) NOT NULL DEFAULT 200000,
        medicine_fee DECIMAL(12,2) NOT NULL DEFAULT 0,
        service_fee DECIMAL(12,2) NOT NULL DEFAULT 0,
        discount DECIMAL(12,2) NOT NULL DEFAULT 0,
        total_amount DECIMAL(12,2) NOT NULL,
        payment_method VARCHAR(30) NULL,
        status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
        note NVARCHAR(255) NULL,
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        paid_at DATETIME2 NULL,
        CONSTRAINT uk_invoice_code UNIQUE (invoice_code),
        CONSTRAINT uk_invoice_appointment UNIQUE (appointment_id)
    );
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.clinic_services)
BEGIN
    INSERT INTO dbo.clinic_services (code, name, category, unit_price, description, active)
    VALUES
        ('DV-KHAM-TQ', N'Khám nội tổng quát', 'CONSULTATION', 200000, N'Khám lâm sàng với bác sĩ nội khoa', 1),
        ('DV-KHAM-TM', N'Khám chuyên khoa Tim mạch', 'CONSULTATION', 300000, N'Khám chuyên khoa tim mạch và tư vấn', 1),
        ('DV-XN-MAU', N'Xét nghiệm công thức máu', 'LAB', 150000, N'Tổng phân tích tế bào máu ngoại vi', 1),
        ('DV-SIEUAM', N'Siêu âm tổng quát ổ bụng', 'IMAGING', 250000, N'Siêu âm chẩn đoán hình ảnh', 1),
        ('DV-ECG', N'Điện tâm đồ (ECG)', 'IMAGING', 180000, N'Đo điện tim 12 chuyển đạo', 1);
END
GO
