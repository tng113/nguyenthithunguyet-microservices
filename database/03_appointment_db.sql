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

IF COL_LENGTH('dbo.appointments', 'created_at') IS NULL
BEGIN
    ALTER TABLE dbo.appointments ADD created_at DATETIME2 NULL;
END
GO

UPDATE dbo.appointments
SET created_at = SYSDATETIME()
WHERE created_at IS NULL;

ALTER TABLE dbo.appointments ALTER COLUMN created_at DATETIME2 NOT NULL;

IF NOT EXISTS (
    SELECT 1
    FROM sys.default_constraints dc
    JOIN sys.columns c
      ON c.object_id = dc.parent_object_id
     AND c.column_id = dc.parent_column_id
    WHERE dc.parent_object_id = OBJECT_ID('dbo.appointments')
      AND c.name = 'created_at'
)
BEGIN
    ALTER TABLE dbo.appointments
        ADD CONSTRAINT DF_appointments_created_at DEFAULT SYSDATETIME() FOR created_at;
END
GO

IF COL_LENGTH('dbo.appointments', 'updated_at') IS NULL
BEGIN
    ALTER TABLE dbo.appointments ADD updated_at DATETIME2 NULL;
END
GO

UPDATE dbo.appointments
SET updated_at = SYSDATETIME()
WHERE updated_at IS NULL;

ALTER TABLE dbo.appointments ALTER COLUMN updated_at DATETIME2 NOT NULL;

IF NOT EXISTS (
    SELECT 1
    FROM sys.default_constraints dc
    JOIN sys.columns c
      ON c.object_id = dc.parent_object_id
     AND c.column_id = dc.parent_column_id
    WHERE dc.parent_object_id = OBJECT_ID('dbo.appointments')
      AND c.name = 'updated_at'
)
BEGIN
    ALTER TABLE dbo.appointments
        ADD CONSTRAINT DF_appointments_updated_at DEFAULT SYSDATETIME() FOR updated_at;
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
