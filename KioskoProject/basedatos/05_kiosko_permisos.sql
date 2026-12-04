USE Kiosko;
GO

GRANT EXECUTE ON dbo.usp_GenerarEncf TO kiosko_app;
GO

GRANT SELECT, INSERT, UPDATE ON dbo.ComprobanteFiscal        TO kiosko_app;
GRANT SELECT, INSERT, UPDATE ON dbo.FacturaElectronica       TO kiosko_app;
GRANT SELECT, INSERT, UPDATE ON dbo.DetalleVenta             TO kiosko_app;
GRANT SELECT, INSERT, UPDATE ON dbo.NotaCredito              TO kiosko_app;
GRANT SELECT, INSERT, UPDATE ON dbo.CierreConsolidadoColmado TO kiosko_app;
GRANT SELECT, INSERT, UPDATE ON dbo.SecuenciaNCF             TO kiosko_app;
GRANT SELECT                 ON dbo.TipoComprobante          TO kiosko_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Producto         TO kiosko_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Persona          TO kiosko_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Cliente          TO kiosko_app;
GO
