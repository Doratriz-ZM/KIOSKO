USE Kiosko;
GO

IF OBJECT_ID('Empleado') IS NULL
CREATE TABLE Empleado (
    persona_id   VARCHAR(20)    NOT NULL,
    usuario      VARCHAR(30)    NOT NULL,
    clave_hash   CHAR(64)       NOT NULL,
    rol          VARCHAR(15)    NOT NULL,
    telefono     VARCHAR(20)    NULL,
    correo       NVARCHAR(120)  NULL,
    activo       BIT            NOT NULL CONSTRAINT DF_Empleado_activo DEFAULT (1),
    fecha_clave  DATETIME2(0)   NOT NULL CONSTRAINT DF_Empleado_fecha_clave DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_Empleado PRIMARY KEY (persona_id),
    CONSTRAINT FK_Empleado_Persona FOREIGN KEY (persona_id) REFERENCES Persona (persona_id),
    CONSTRAINT UQ_Empleado_usuario UNIQUE (usuario),
    CONSTRAINT CK_Empleado_rol CHECK (rol IN ('ADMINISTRADOR', 'SUPERVISOR', 'CAJERO'))
);
GO

IF OBJECT_ID('Caja') IS NULL
CREATE TABLE Caja (
    caja_id  INT IDENTITY(1,1) NOT NULL,
    nombre   NVARCHAR(60)      NOT NULL,
    activa   BIT               NOT NULL CONSTRAINT DF_Caja_activa DEFAULT (1),
    CONSTRAINT PK_Caja PRIMARY KEY (caja_id),
    CONSTRAINT UQ_Caja_nombre UNIQUE (nombre)
);
GO

IF OBJECT_ID('Turno') IS NULL
CREATE TABLE Turno (
    turno_id          INT IDENTITY(1,1) NOT NULL,
    caja_id           INT               NOT NULL,
    empleado_id       VARCHAR(20)       NOT NULL,
    apertura          DATETIME2(0)      NOT NULL CONSTRAINT DF_Turno_apertura DEFAULT (SYSDATETIME()),
    cierre            DATETIME2(0)      NULL,
    fondo_inicial     DECIMAL(18,2)     NOT NULL CONSTRAINT DF_Turno_fondo DEFAULT (0),
    total_ventas      DECIMAL(18,2)     NULL,
    efectivo_contado  DECIMAL(18,2)     NULL,
    diferencia        DECIMAL(18,2)     NULL,
    observaciones     NVARCHAR(250)     NULL,
    CONSTRAINT PK_Turno PRIMARY KEY (turno_id),
    CONSTRAINT FK_Turno_Caja FOREIGN KEY (caja_id) REFERENCES Caja (caja_id),
    CONSTRAINT FK_Turno_Empleado FOREIGN KEY (empleado_id) REFERENCES Empleado (persona_id),
    CONSTRAINT CK_Turno_fechas CHECK (cierre IS NULL OR cierre >= apertura)
);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UX_Turno_abierto')
CREATE UNIQUE INDEX UX_Turno_abierto ON Turno (caja_id) WHERE cierre IS NULL;
GO

IF OBJECT_ID('ClienteContacto') IS NULL
CREATE TABLE ClienteContacto (
    persona_id  VARCHAR(20)    NOT NULL,
    correo      NVARCHAR(120)  NOT NULL,
    CONSTRAINT PK_ClienteContacto PRIMARY KEY (persona_id),
    CONSTRAINT FK_ClienteContacto_Cliente FOREIGN KEY (persona_id) REFERENCES Cliente (persona_id) ON DELETE CASCADE
);
GO

IF NOT EXISTS (SELECT 1 FROM Persona WHERE persona_id = 'E001')
INSERT INTO Persona (persona_id, nombre, rnc) VALUES ('E001', N'José Pedro', NULL);
GO

IF NOT EXISTS (SELECT 1 FROM Empleado WHERE usuario = 'jpedro')
INSERT INTO Empleado (persona_id, usuario, clave_hash, rol)
VALUES ('E001', 'jpedro', '69b88e5d81a02b7bd7b7a92ca5b0a4f2fadfbf26c1e30286d8731fca16bde0b7', 'ADMINISTRADOR');
GO

IF NOT EXISTS (SELECT 1 FROM Caja)
INSERT INTO Caja (nombre) VALUES (N'Caja 1 · Mostrador'), (N'Caja 2 · Entrada'), (N'Caja 3 · Despacho');
GO

IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'kiosko_app')
BEGIN
    GRANT SELECT, INSERT, UPDATE, DELETE ON Empleado        TO kiosko_app;
    GRANT SELECT, INSERT, UPDATE, DELETE ON Caja            TO kiosko_app;
    GRANT SELECT, INSERT, UPDATE, DELETE ON Turno           TO kiosko_app;
    GRANT SELECT, INSERT, UPDATE, DELETE ON ClienteContacto TO kiosko_app;
END;
GO
