-- ============================================================
-- WellNest - Appointment Service Database (SQL Server: appointment_db)
-- ============================================================
IF DB_ID('appointment_db') IS NULL
BEGIN
    CREATE DATABASE appointment_db;
END
GO

USE appointment_db;
GO

IF OBJECT_ID('dbo.appointments', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.appointments (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        patient_id BIGINT NOT NULL,
        doctor_id BIGINT NOT NULL,
        appointment_at DATETIME2 NOT NULL,
        reason NVARCHAR(255) NULL,
        notes NVARCHAR(255) NULL,
        status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

IF OBJECT_ID('dbo.clinic_notifications', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.clinic_notifications (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        event_type VARCHAR(50) NOT NULL,
        title NVARCHAR(150) NOT NULL,
        message NVARCHAR(500) NOT NULL,
        reference_id BIGINT NULL,
        is_read BIT NOT NULL DEFAULT 0,
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

-- Sample seed appointment if empty
IF NOT EXISTS (SELECT 1 FROM dbo.appointments)
BEGIN
    INSERT INTO dbo.appointments (patient_id, doctor_id, appointment_at, reason, status)
    VALUES
        (1, 1, DATEADD(HOUR, 24, SYSDATETIME()), N'Khám sức khỏe tổng quát định kỳ', 'CONFIRMED'),
        (2, 2, DATEADD(HOUR, 30, SYSDATETIME()), N'Đau ngực nhẹ khi vận động', 'PENDING');
END
GO
