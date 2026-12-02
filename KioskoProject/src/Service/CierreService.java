package Service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import model.CierreConsolidadoColmado;
import model.FacturaElectronica;
import repository.ComprobantesBD;


public class CierreService {

    public CierreConsolidadoColmado generar(LocalDate fecha) throws SQLException {
        ComprobantesBD bd = Servicios.comprobantes();
        if (bd.existeCierre(fecha)) throw new IllegalStateException("Ya existe el cierre del " + fecha + ".");
        List<FacturaElectronica> facturas = bd.facturasSinCierre(fecha);
        if (facturas.isEmpty()) throw new IllegalStateException("No hay facturas de consumo (32) pendientes de cierre para esa fecha.");
        CierreConsolidadoColmado c = Servicios.facturacion().emitirCierre(fecha, facturas);
        Servicios.envioDGII().enviar(c);
        Servicios.envioDGII().resolver(c);
        return c;
    }
}
