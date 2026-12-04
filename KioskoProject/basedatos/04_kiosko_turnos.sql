USE Kiosko;
GO

IF OBJECT_ID('TurnoComprobante') IS NULL
CREATE TABLE TurnoComprobante (
    turno_id        INT NOT NULL,
    comprobante_id  INT NOT NULL,
    CONSTRAINT PK_TurnoComprobante PRIMARY KEY (comprobante_id),
    CONSTRAINT FK_TurnoComprobante_Turno FOREIGN KEY (turno_id) REFERENCES Turno (turno_id),
    CONSTRAINT FK_TurnoComprobante_CF FOREIGN KEY (comprobante_id) REFERENCES ComprobanteFiscal (comprobante_id)
);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_TurnoComprobante_turno')
CREATE INDEX IX_TurnoComprobante_turno ON TurnoComprobante (turno_id);
GO

IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'kiosko_app')
    GRANT SELECT, INSERT ON TurnoComprobante TO kiosko_app;
GO
