
IF DB_ID(N'Kiosko') IS NULL
    CREATE DATABASE Kiosko;
GO
USE Kiosko;
GO

/* ---------- Catálogos ---------- */

CREATE TABLE dbo.TipoComprobante (
    codigo          CHAR(2)        NOT NULL,
    descripcion     NVARCHAR(100)  NOT NULL,
    activo          BIT            NOT NULL CONSTRAINT DF_TipoComprobante_activo DEFAULT (1),
    CONSTRAINT PK_TipoComprobante PRIMARY KEY (codigo),
    CONSTRAINT CK_TipoComprobante_codigo CHECK (codigo LIKE '[0-9][0-9]')
);
GO

CREATE TABLE dbo.SecuenciaNCF (
    tipo_ecf            CHAR(2)  NOT NULL,
    prefijo             CHAR(1)  NOT NULL CONSTRAINT DF_SecuenciaNCF_prefijo DEFAULT ('E'),
    secuencia_actual    BIGINT   NOT NULL CONSTRAINT DF_SecuenciaNCF_actual DEFAULT (0),
    secuencia_maxima    BIGINT   NOT NULL,
    fecha_vencimiento   DATE     NULL,
    CONSTRAINT PK_SecuenciaNCF PRIMARY KEY (tipo_ecf),
    CONSTRAINT FK_SecuenciaNCF_Tipo FOREIGN KEY (tipo_ecf) REFERENCES dbo.TipoComprobante (codigo),
    CONSTRAINT CK_SecuenciaNCF_rango CHECK (secuencia_actual >= 0 AND secuencia_actual <= secuencia_maxima
                                            AND secuencia_maxima <= 9999999999)
);
GO

/* ---------- Personas ---------- */

CREATE TABLE dbo.Persona (
    persona_id      VARCHAR(20)    NOT NULL,
    nombre          NVARCHAR(150)  NOT NULL,
    rnc             VARCHAR(11)    NULL,
    fecha_registro  DATETIME2(0)   NOT NULL CONSTRAINT DF_Persona_fecha DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_Persona PRIMARY KEY (persona_id),
    CONSTRAINT CK_Persona_rnc CHECK (rnc IS NULL OR (rnc NOT LIKE '%[^0-9]%' AND LEN(rnc) IN (9, 11)))
);
GO
-- RNC único cuando existe (consumidores finales pueden no tenerlo)
CREATE UNIQUE INDEX UX_Persona_rnc ON dbo.Persona (rnc) WHERE rnc IS NOT NULL;
GO

CREATE TABLE dbo.Cliente (
    persona_id        VARCHAR(20)    NOT NULL,
    tipo_comprobante  CHAR(2)        NOT NULL,
    direccion         NVARCHAR(250)  NULL,
    telefono          VARCHAR(20)    NULL,
    CONSTRAINT PK_Cliente PRIMARY KEY (persona_id),
    CONSTRAINT FK_Cliente_Persona FOREIGN KEY (persona_id) REFERENCES dbo.Persona (persona_id) ON DELETE CASCADE,
    CONSTRAINT FK_Cliente_Tipo FOREIGN KEY (tipo_comprobante) REFERENCES dbo.TipoComprobante (codigo)
);
GO

/* ---------- Productos ---------- */

CREATE TABLE dbo.Producto (
    codigo        VARCHAR(20)    NOT NULL,
    descripcion   NVARCHAR(200)  NOT NULL,
    precio        DECIMAL(18,2)  NOT NULL,
    stock         INT            NOT NULL CONSTRAINT DF_Producto_stock DEFAULT (0),
    aplica_itbis  BIT            NOT NULL CONSTRAINT DF_Producto_itbis DEFAULT (1),
    CONSTRAINT PK_Producto PRIMARY KEY (codigo),
    CONSTRAINT CK_Producto_precio CHECK (precio >= 0),
    CONSTRAINT CK_Producto_stock  CHECK (stock >= 0)
);
GO

/* ---------- Comprobantes fiscales (supertipo) ---------- */

CREATE TABLE dbo.ComprobanteFiscal (
    comprobante_id  INT IDENTITY(1,1) NOT NULL,
    encf            VARCHAR(13)    NULL,
    tipo_ecf        CHAR(2)        NULL,
    clase           CHAR(3)        NOT NULL,
    fecha_emision   DATE           NOT NULL CONSTRAINT DF_CF_fecha DEFAULT (CAST(GETDATE() AS DATE)),
    subtotal        DECIMAL(18,2)  NOT NULL CONSTRAINT DF_CF_subtotal DEFAULT (0),
    itbis           DECIMAL(18,2)  NOT NULL CONSTRAINT DF_CF_itbis DEFAULT (0),
    total           DECIMAL(18,2)  NOT NULL CONSTRAINT DF_CF_total DEFAULT (0),
    estado_dgii     VARCHAR(20)    NOT NULL CONSTRAINT DF_CF_estado DEFAULT ('PENDIENTE'),
    CONSTRAINT PK_ComprobanteFiscal PRIMARY KEY (comprobante_id),
    CONSTRAINT FK_CF_Tipo FOREIGN KEY (tipo_ecf) REFERENCES dbo.TipoComprobante (codigo),
    CONSTRAINT CK_CF_clase  CHECK (clase IN ('FAC', 'NCR', 'CIE')),
    CONSTRAINT CK_CF_estado CHECK (estado_dgii IN ('PENDIENTE', 'ACEPTADO', 'ACEPTADO_COND', 'RECHAZADO', 'ANULADO')),
    CONSTRAINT CK_CF_encf   CHECK (encf IS NULL OR encf LIKE 'E[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]'),

    CONSTRAINT CK_CF_encf_requerido CHECK (clase = 'CIE' OR (encf IS NOT NULL AND tipo_ecf IS NOT NULL)),
    CONSTRAINT CK_CF_montos CHECK (subtotal >= 0 AND itbis >= 0 AND total = subtotal + itbis)
);
GO
CREATE UNIQUE INDEX UX_CF_encf ON dbo.ComprobanteFiscal (encf) WHERE encf IS NOT NULL;
CREATE INDEX IX_CF_fecha ON dbo.ComprobanteFiscal (fecha_emision, clase);
GO

/* ---------- Subtipos ---------- */

CREATE TABLE dbo.CierreConsolidadoColmado (
    comprobante_id  INT            NOT NULL,
    fecha_cierre    DATE           NOT NULL,
    total_ventas    DECIMAL(18,2)  NOT NULL CONSTRAINT DF_Cierre_total DEFAULT (0),
    CONSTRAINT PK_Cierre PRIMARY KEY (comprobante_id),
    CONSTRAINT FK_Cierre_CF FOREIGN KEY (comprobante_id) REFERENCES dbo.ComprobanteFiscal (comprobante_id),
    CONSTRAINT UQ_Cierre_fecha UNIQUE (fecha_cierre),
    CONSTRAINT CK_Cierre_total CHECK (total_ventas >= 0)
);
GO

CREATE TABLE dbo.FacturaElectronica (
    comprobante_id  INT          NOT NULL,
    cliente_id      VARCHAR(20)  NOT NULL,
    cierre_id       INT          NULL,
    CONSTRAINT PK_FacturaElectronica PRIMARY KEY (comprobante_id),
    CONSTRAINT FK_Factura_CF      FOREIGN KEY (comprobante_id) REFERENCES dbo.ComprobanteFiscal (comprobante_id),
    CONSTRAINT FK_Factura_Cliente FOREIGN KEY (cliente_id) REFERENCES dbo.Cliente (persona_id),
    CONSTRAINT FK_Factura_Cierre  FOREIGN KEY (cierre_id) REFERENCES dbo.CierreConsolidadoColmado (comprobante_id)
);
GO
CREATE INDEX IX_Factura_cliente ON dbo.FacturaElectronica (cliente_id);
CREATE INDEX IX_Factura_cierre  ON dbo.FacturaElectronica (cierre_id) WHERE cierre_id IS NOT NULL;
GO

CREATE TABLE dbo.NotaCredito (
    comprobante_id     INT            NOT NULL,
    factura_origen_id  INT            NOT NULL,
    motivo             NVARCHAR(250)  NOT NULL,
    CONSTRAINT PK_NotaCredito PRIMARY KEY (comprobante_id),
    CONSTRAINT FK_NC_CF      FOREIGN KEY (comprobante_id) REFERENCES dbo.ComprobanteFiscal (comprobante_id),
    CONSTRAINT FK_NC_Factura FOREIGN KEY (factura_origen_id) REFERENCES dbo.FacturaElectronica (comprobante_id)
);
GO
CREATE INDEX IX_NC_factura ON dbo.NotaCredito (factura_origen_id);
GO

/* ---------- Detalle de venta (composición de FacturaElectronica) ---------- */

CREATE TABLE dbo.DetalleVenta (
    detalle_id       INT IDENTITY(1,1) NOT NULL,
    factura_id       INT            NOT NULL,
    producto_codigo  VARCHAR(20)    NOT NULL,
    cantidad         INT            NOT NULL,
    precio_unitario  DECIMAL(18,2)  NOT NULL,
    tasa_itbis       DECIMAL(5,2)   NOT NULL CONSTRAINT DF_Detalle_tasa DEFAULT (18.00),
    subtotal         AS (CAST(cantidad * precio_unitario AS DECIMAL(18,2))) PERSISTED,
    monto_itbis      AS (CAST(ROUND(cantidad * precio_unitario * tasa_itbis / 100, 2) AS DECIMAL(18,2))) PERSISTED,
    CONSTRAINT PK_DetalleVenta PRIMARY KEY (detalle_id),
    CONSTRAINT FK_Detalle_Factura  FOREIGN KEY (factura_id) REFERENCES dbo.FacturaElectronica (comprobante_id) ON DELETE CASCADE,
    CONSTRAINT FK_Detalle_Producto FOREIGN KEY (producto_codigo) REFERENCES dbo.Producto (codigo),
    CONSTRAINT UQ_Detalle_linea    UNIQUE (factura_id, producto_codigo),
    CONSTRAINT CK_Detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT CK_Detalle_precio   CHECK (precio_unitario >= 0),
    CONSTRAINT CK_Detalle_tasa     CHECK (tasa_itbis IN (0, 16, 18))
);
GO
CREATE INDEX IX_Detalle_producto ON dbo.DetalleVenta (producto_codigo);
GO

/* ---------- Datos semilla: tipos de e-CF (DGII) ---------- */

INSERT INTO dbo.TipoComprobante (codigo, descripcion) VALUES
 ('31', N'Factura de Crédito Fiscal Electrónica'),
 ('32', N'Factura de Consumo Electrónica'),
 ('33', N'Nota de Débito Electrónica'),
 ('34', N'Nota de Crédito Electrónica'),
 ('41', N'Compras Electrónico'),
 ('43', N'Gastos Menores Electrónico'),
 ('44', N'Regímenes Especiales Electrónico'),
 ('45', N'Gubernamental Electrónico'),
 ('46', N'Comprobante de Exportaciones Electrónico'),
 ('47', N'Comprobante para Pagos al Exterior Electrónico');
GO

INSERT INTO dbo.SecuenciaNCF (tipo_ecf, secuencia_maxima) VALUES
 ('31', 9999999999), ('32', 9999999999), ('34', 9999999999);
GO

/* ---------- Generación atómica del siguiente e-NCF (GeneradorNCF.generarEncf) ---------- */

CREATE OR ALTER PROCEDURE dbo.usp_GenerarEncf
    @tipo_ecf CHAR(2),
    @encf     VARCHAR(13) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @sig TABLE (prefijo CHAR(1), seq BIGINT);

    UPDATE dbo.SecuenciaNCF WITH (UPDLOCK, HOLDLOCK)
       SET secuencia_actual = secuencia_actual + 1
    OUTPUT inserted.prefijo, inserted.secuencia_actual INTO @sig
     WHERE tipo_ecf = @tipo_ecf
       AND secuencia_actual < secuencia_maxima
       AND (fecha_vencimiento IS NULL OR fecha_vencimiento >= CAST(GETDATE() AS DATE));

    IF NOT EXISTS (SELECT 1 FROM @sig)
        THROW 50001, N'Secuencia agotada, vencida o tipo de e-CF no configurado.', 1;

    SELECT @encf = prefijo + @tipo_ecf + RIGHT(REPLICATE('0', 10) + CAST(seq AS VARCHAR(10)), 10)
      FROM @sig;
END;
GO
