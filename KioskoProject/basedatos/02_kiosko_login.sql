USE master;
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'kiosko_app')
    CREATE LOGIN kiosko_app WITH PASSWORD = 'casita23!', CHECK_POLICY = OFF;
GO

USE Kiosko;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'kiosko_app')
    CREATE USER kiosko_app FOR LOGIN kiosko_app;
GO

ALTER ROLE db_datareader ADD MEMBER kiosko_app;
ALTER ROLE db_datawriter ADD MEMBER kiosko_app;
GO
