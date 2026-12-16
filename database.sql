IF DB_ID(N'GymEquipment') IS NULL CREATE DATABASE GymEquipment;
GO
USE GymEquipment;
GO
IF OBJECT_ID(N'dbo.equipment', N'U') IS NULL
BEGIN
CREATE TABLE dbo.equipment (
 id INT IDENTITY(1,1) PRIMARY KEY,
 code NVARCHAR(30) NOT NULL UNIQUE,
 name NVARCHAR(100) NOT NULL,
 manufacturer NVARCHAR(80) NOT NULL,
 muscle_group NVARCHAR(80) NOT NULL,
 price DECIMAL(12,2) NOT NULL CHECK(price>=0),
 qty INT NOT NULL CHECK(qty>=0)
);
INSERT INTO dbo.equipment(code,name,manufacturer,muscle_group,price,qty) VALUES
(N'GYM001',N'Leg Press',N'Matrix',N'Крака',4500,2),
(N'GYM002',N'Hip Thrust',N'Technogym',N'Седалище',3800,1),
(N'GYM003',N'Shoulder Press',N'Matrix',N'Рамене',2900,3),
(N'GYM004',N'Hack Squat',N'Technogym',N'Крака',4200,2);
END;
GO
