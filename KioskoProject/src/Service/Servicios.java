package Service;

import repository.ComprobantesBD;
import repository.SecuenciaNCFBD;
import util.GeneradorNCF;


public final class Servicios {

    private Servicios() {}

    public static GeneradorNCF.FuenteEncf fuenteEncf = tipo -> {
        try {
            return SecuenciaNCFBD.siguiente(tipo);
        } catch (IllegalStateException e) {
            String m = String.valueOf(e.getMessage()).toUpperCase();
            if (m.contains("EXECUTE") || m.contains("PERMIS") || m.contains("COULD NOT FIND STORED PROCEDURE") || m.contains("NO SE ENCONTR"))
                return repository.SecuenciaBD.siguienteDirecto(tipo);
            throw e;
        }
    };

    private static FacturacionService facturacion;
    private static EnvioDGIIService envio;
    private static final ComprobantesBD comprobantes = new ComprobantesBD();

    public static synchronized FacturacionService facturacion() {
        if (facturacion == null) facturacion = new FacturacionService(comprobantes, new GeneradorNCF(e -> fuenteEncf.siguiente(e)));
        return facturacion;
    }

    public static synchronized EnvioDGIIService envioDGII() {
        if (envio == null) envio = new EnvioDGIIService(facturacion());
        return envio;
    }

    public static ComprobantesBD comprobantes() { return comprobantes; }

    public static final ProductoService productos = new ProductoService();
    public static final ClienteService clientes = new ClienteService();
    public static final SecuenciaService secuencias = new SecuenciaService();
    public static final EmpleadoService empleados = new EmpleadoService();
    public static final CajaService cajas = new CajaService();
    public static final CierreService cierres = new CierreService();
    public static final ExportacionService exportacion = new ExportacionService();
}
