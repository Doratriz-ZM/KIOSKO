package Service;

import java.time.LocalDate;
import java.util.Locale;

import model.DetalleVenta;
import repository.AlmacenDatos.ComprobanteRegistro;
import repository.ConexionBD;


public final class XmlECF {

    private XmlECF() {}

    public static String empresa(String clave, String porDefecto) {
        return ConexionBD.config().getProperty("empresa." + clave, porDefecto);
    }

    public static String generar(ComprobanteRegistro c) {
        StringBuilder x = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<ECF>\n  <Encabezado>\n    <Version>1.0</Version>\n    <IdDoc>\n");
        x.append("      <TipoeCF>").append(c.esNotaCredito() ? "34" : esc(c.tipoEcf())).append("</TipoeCF>\n");
        x.append("      <eNCF>").append(esc(c.encf())).append("</eNCF>\n");
        x.append("    </IdDoc>\n    <Emisor>\n");
        x.append("      <RNCEmisor>").append(esc(empresa("rnc", ""))).append("</RNCEmisor>\n");
        x.append("      <RazonSocialEmisor>").append(esc(empresa("nombre", ""))).append("</RazonSocialEmisor>\n");
        x.append("      <FechaEmision>").append(fecha(c.fecha())).append("</FechaEmision>\n    </Emisor>\n");
        if (c.cliente() != null) {
            x.append("    <Comprador>\n");
            if (c.clienteRnc() != null) x.append("      <RNCComprador>").append(esc(c.clienteRnc())).append("</RNCComprador>\n");
            x.append("      <RazonSocialComprador>").append(esc(c.clienteNombre())).append("</RazonSocialComprador>\n    </Comprador>\n");
        }
        x.append("    <Totales>\n");
        x.append("      <MontoGravadoTotal>").append(monto(c.subtotal())).append("</MontoGravadoTotal>\n");
        x.append("      <TotalITBIS>").append(monto(c.itbis())).append("</TotalITBIS>\n");
        x.append("      <MontoTotal>").append(monto(c.total())).append("</MontoTotal>\n");
        x.append("    </Totales>\n  </Encabezado>\n");
        if (c.esNotaCredito()) {
            x.append("  <InformacionReferencia>\n      <NCFModificado>").append(esc(c.encfOrigen())).append("</NCFModificado>\n");
            x.append("      <RazonModificacion>").append(esc(c.motivo())).append("</RazonModificacion>\n  </InformacionReferencia>\n");
        }
        if (!c.detalles().isEmpty()) {
            x.append("  <DetallesItems>\n");
            int n = 1;
            for (DetalleVenta d : c.detalles()) {
                x.append("    <Item>\n      <NumeroLinea>").append(n++).append("</NumeroLinea>\n");
                x.append("      <NombreItem>").append(esc(d.getProducto().getNombre())).append("</NombreItem>\n");
                x.append("      <CantidadItem>").append(d.getCantidad()).append("</CantidadItem>\n");
                x.append("      <PrecioUnitarioItem>").append(monto(d.getProducto().getPrecioVenta())).append("</PrecioUnitarioItem>\n");
                x.append("      <MontoItem>").append(monto(d.getSubtotal())).append("</MontoItem>\n    </Item>\n");
            }
            x.append("  </DetallesItems>\n");
        }
        return x.append("</ECF>").toString();
    }

    private static String esc(String s) { return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }
    private static String fecha(LocalDate d) { return d == null ? "" : String.format("%02d-%02d-%d", d.getDayOfMonth(), d.getMonthValue(), d.getYear()); }
    private static String monto(double v) { return String.format(Locale.US, "%.2f", v); }
}
