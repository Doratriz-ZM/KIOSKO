package repository;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

import model.CierreConsolidadoColmado;
import model.abstractas.ComprobanteFiscal;
import model.Cliente;
import model.DetalleVenta;
import model.FacturaElectronica;
import model.NotaCredito;
import model.Producto;


public final class AlmacenDatos {

    public static final int STOCK_MINIMO = 10;

    public enum EstadoDGII {
        ACEPTADO, PROCESANDO, RECHAZADO, CONDICIONAL, ANULADO;

        static EstadoDGII deBD(String v) {
            switch (v == null ? "" : v.trim()) {
                case "ACEPTADO": return ACEPTADO;
                case "ACEPTADO_COND": return CONDICIONAL;
                case "RECHAZADO": return RECHAZADO;
                case "ANULADO": return ANULADO;
                default: return PROCESANDO; // PENDIENTE
            }
        }
    }

   
    public record ClienteRegistro(String id, Cliente cliente, String tipoEcf, int facturasMes, double facturadoMes) {
        public String iniciales() {
            String[] p = cliente.getNombre().trim().split("\\s+");
            String s = p.length == 1 ? p[0].substring(0, Math.min(2, p[0].length())) : "" + p[0].charAt(0) + p[1].charAt(0);
            return s.toUpperCase();
        }
        public boolean tieneRnc() { return cliente.getRncCedula() != null && !cliente.getRncCedula().isBlank(); }
    }

    public record ComprobanteRegistro(int id, String clase, String tipoEcf, String encf, LocalDate fecha, EstadoDGII estado,
                                      double subtotal, double itbis, double total,
                                      String clienteId, Cliente cliente, ComprobanteFiscal comprobante, List<DetalleVenta> detalles,
                                      String motivo, Integer facturaOrigenId, String encfOrigen, LocalDate fechaCierre) {
        public boolean esFactura() { return "FAC".equals(clase); }
        public boolean esNotaCredito() { return "NCR".equals(clase); }
        public boolean esCierre() { return "CIE".equals(clase); }
       
        public double totalConSigno() { return esNotaCredito() ? -total : total; }
        public String numero() {
            if (encf != null && !esCierre()) return encf;
            LocalDate d = fechaCierre != null ? fechaCierre : fecha;
            return String.format("Cierre %02d/%02d/%d", d.getDayOfMonth(), d.getMonthValue(), d.getYear());
        }
        public String clienteNombre() { return cliente != null ? cliente.getNombre() : esCierre() ? "Cierre del día" : "—"; }
        public String clienteRnc() { return cliente != null ? cliente.getRncCedula() : null; }
        public String tipoTexto() {
            if (esCierre()) return "Cierre consolidado";
            if (esNotaCredito()) return "Nota de Crédito";
            return "31".equals(tipoEcf) ? "Factura de Crédito Fiscal" : "32".equals(tipoEcf) ? "Factura de Consumo" : "Comprobante " + tipoEcf;
        }
    }

   
    public record Secuencia(String tipo, String nombre, String prefijo, long actual, long maximo, LocalDate vence) {
        public String proximo() { return prefijo + tipo + String.format("%010d", actual + 1); }
        public double uso() { return maximo == 0 ? 0 : (double) actual / maximo; }
    }

   
    public record Resumen(int facturas, double subtotal, double itbis, double total, int notas, double totalNotas,
                          int ecf, int aceptados, int pendientes, int rechazados, int condicionales, boolean cerrado) {
        public double ticketPromedio() { return facturas == 0 ? 0 : total / facturas; }
    }

    public record VentaDia(LocalDate fecha, double total, int facturas) {}

    public record ProductoVendido(Producto producto, int unidades) {}


    private static final String SQL_PRODUCTO = "SELECT codigo, descripcion, precio, stock, aplica_itbis FROM Producto";

    private static Producto producto(ResultSet rs) throws SQLException {
        return new Producto(rs.getString("codigo"), rs.getString("descripcion"), null, 0,
                rs.getDouble("precio"), rs.getBoolean("aplica_itbis") ? 18 : 0, rs.getInt("stock"));
    }

    public List<Producto> listarProductos() throws SQLException {
        List<Producto> l = new ArrayList<>();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(SQL_PRODUCTO + " ORDER BY descripcion");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) l.add(producto(rs));
        }
        return l;
    }

    public Producto buscarProducto(String codigo) throws SQLException {
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(SQL_PRODUCTO + " WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? producto(rs) : null; }
        }
    }

    public static boolean stockBajo(Producto p) { return p.getStockDisponible() < STOCK_MINIMO; }


    public List<ClienteRegistro> listarClientes() throws SQLException {
        LocalDate ini = LocalDate.now().withDayOfMonth(1);
        boolean contacto = Esquema.existe("ClienteContacto");
        String sql = "SELECT p.persona_id, p.nombre, p.rnc, c.tipo_comprobante, c.direccion, c.telefono, "
                + (contacto ? "cc.correo, " : "NULL AS correo, ")
                + "ISNULL(m.facturas, 0) AS facturas_mes, ISNULL(m.total, 0) AS total_mes "
                + "FROM Cliente c JOIN Persona p ON p.persona_id = c.persona_id "
                + (contacto ? "LEFT JOIN ClienteContacto cc ON cc.persona_id = c.persona_id " : "")
                + "LEFT JOIN (SELECT f.cliente_id, COUNT(*) AS facturas, SUM(cf.total) AS total "
                + "           FROM FacturaElectronica f JOIN ComprobanteFiscal cf ON cf.comprobante_id = f.comprobante_id "
                + "           WHERE cf.estado_dgii <> 'ANULADO' AND cf.fecha_emision >= ? AND cf.fecha_emision < ? "
                + "           GROUP BY f.cliente_id) m ON m.cliente_id = c.persona_id "
                + "ORDER BY p.nombre";
        List<ClienteRegistro> l = new ArrayList<>();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(ini));
            ps.setDate(2, java.sql.Date.valueOf(ini.plusMonths(1)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente cl = new Cliente(rs.getString("persona_id"), rs.getString("nombre"), rs.getString("rnc"), rs.getString("tipo_comprobante"),
                        rs.getString("direccion"), rs.getString("telefono"), rs.getString("correo"));
                    l.add(new ClienteRegistro(rs.getString("persona_id"), cl, rs.getString("tipo_comprobante"), rs.getInt("facturas_mes"), rs.getDouble("total_mes")));
                }
            }
        }
        return l;
    }

    public ClienteRegistro buscarCliente(String rnc) throws SQLException {
        for (ClienteRegistro r : listarClientes()) if (rnc != null && rnc.equals(r.cliente().getRncCedula())) return r;
        return null;
    }


    private static final String SQL_COMPROBANTE =
          "SELECT cf.comprobante_id, cf.encf, cf.tipo_ecf, cf.clase, cf.fecha_emision, cf.subtotal, cf.itbis, cf.total, cf.estado_dgii, "
        + "       COALESCE(f.cliente_id, fo.cliente_id) AS cliente_id, "
        + "       COALESCE(pf.nombre, po.nombre) AS cliente_nombre, COALESCE(pf.rnc, po.rnc) AS cliente_rnc, "
        + "       COALESCE(cl.direccion, clo.direccion) AS cliente_direccion, COALESCE(cl.telefono, clo.telefono) AS cliente_telefono, "
        + "       nc.motivo, nc.factura_origen_id, cfo.encf AS encf_origen, ci.fecha_cierre "
        + "FROM ComprobanteFiscal cf "
        + "LEFT JOIN FacturaElectronica f ON f.comprobante_id = cf.comprobante_id "
        + "LEFT JOIN Cliente cl ON cl.persona_id = f.cliente_id "
        + "LEFT JOIN Persona pf ON pf.persona_id = f.cliente_id "
        + "LEFT JOIN NotaCredito nc ON nc.comprobante_id = cf.comprobante_id "
        + "LEFT JOIN FacturaElectronica fo ON fo.comprobante_id = nc.factura_origen_id "
        + "LEFT JOIN ComprobanteFiscal cfo ON cfo.comprobante_id = nc.factura_origen_id "
        + "LEFT JOIN Cliente clo ON clo.persona_id = fo.cliente_id "
        + "LEFT JOIN Persona po ON po.persona_id = fo.cliente_id "
        + "LEFT JOIN CierreConsolidadoColmado ci ON ci.comprobante_id = cf.comprobante_id ";

    private static final String ORDEN = " ORDER BY cf.fecha_emision DESC, cf.comprobante_id DESC";


    public List<ComprobanteRegistro> listarComprobantes(LocalDate desde, LocalDate hasta) throws SQLException {
        return consultarComprobantes(SQL_COMPROBANTE + "WHERE cf.fecha_emision >= ? AND cf.fecha_emision < ?" + ORDEN,
            java.sql.Date.valueOf(desde), java.sql.Date.valueOf(hasta));
    }


    public List<ComprobanteRegistro> listarComprobantes() throws SQLException {
        return consultarComprobantes(SQL_COMPROBANTE + ORDEN.trim());
    }


    public List<ComprobanteRegistro> ultimosComprobantes(int n) throws SQLException {
        return consultarComprobantes(SQL_COMPROBANTE.replaceFirst("SELECT ", "SELECT TOP (" + Math.max(1, n) + ") ") + "WHERE cf.clase <> 'CIE'" + ORDEN);
    }


    public List<ComprobanteRegistro> comprobantesDeCliente(String clienteId) throws SQLException {
        return consultarComprobantes(SQL_COMPROBANTE + "WHERE (f.cliente_id = ? OR fo.cliente_id = ?)" + ORDEN, clienteId, clienteId);
    }

    public ComprobanteRegistro buscarComprobante(int id) throws SQLException {
        List<ComprobanteRegistro> l = consultarComprobantes(SQL_COMPROBANTE + "WHERE cf.comprobante_id = ?", id);
        return l.isEmpty() ? null : l.get(0);
    }

    private List<ComprobanteRegistro> consultarComprobantes(String sql, Object... params) throws SQLException {
        try (Connection c = ConexionBD.abrir()) {
            List<Object[]> filas = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        java.sql.Date fc = rs.getDate("fecha_cierre");
                        Object foi = rs.getObject("factura_origen_id");
                        filas.add(new Object[]{rs.getInt("comprobante_id"), rs.getString("encf"), rs.getString("tipo_ecf"), rs.getString("clase").trim(),
                            rs.getDate("fecha_emision").toLocalDate(), rs.getString("estado_dgii"), rs.getDouble("subtotal"), rs.getDouble("itbis"), rs.getDouble("total"),
                            rs.getString("cliente_id"), rs.getString("cliente_nombre"), rs.getString("cliente_rnc"), rs.getString("cliente_direccion"), rs.getString("cliente_telefono"),
                            rs.getString("motivo"), foi == null ? null : ((Number) foi).intValue(), rs.getString("encf_origen"), fc == null ? null : fc.toLocalDate()});
                    }
                }
            }
            Map<Integer, List<DetalleVenta>> detalles = detalles(c, filas);
            List<ComprobanteRegistro> l = new ArrayList<>();
            for (Object[] f : filas) {
                int id = (Integer) f[0]; String encf = (String) f[1], clase = (String) f[3]; LocalDate fecha = (LocalDate) f[4];
                Cliente cliente = f[9] == null ? null : new Cliente((String) f[9], (String) f[10], (String) f[11], null, (String) f[12], (String) f[13], null);
                ComprobanteFiscal modelo = null;
                List<DetalleVenta> lineas = detalles.getOrDefault(id, List.of());
                if (clase.equals("FAC")) {
                    FacturaElectronica fe = new FacturaElectronica(encf, fecha, cliente, (String) f[2]);
                    
                    
                    
                    for (DetalleVenta d : lineas) fe.agregarDetalle(new DetalleVenta(d.getProducto(), d.getCantidad()));
                    modelo = fe;
                } else if (clase.equals("NCR")) {
                    FacturaElectronica origen = f[16] == null ? null : new FacturaElectronica((String) f[16], fecha, cliente);
                    if (origen != null && f[15] != null) origen.setId((Integer) f[15]);
                    modelo = new NotaCredito(encf, fecha, origen, (String) f[14]);
                } else if (clase.equals("CIE")) {
                    modelo = new CierreConsolidadoColmado(encf, f[17] != null ? (LocalDate) f[17] : fecha);
                }
                if (modelo != null) {
                    modelo.setId(id);
                    EstadoDGII e = EstadoDGII.deBD((String) f[5]);
                    if (e != null) modelo.setEstado(model.EstadoDGII.valueOf(e.name()));
                }
                l.add(new ComprobanteRegistro(id, clase, (String) f[2], encf, fecha, EstadoDGII.deBD((String) f[5]),
                    (Double) f[6], (Double) f[7], (Double) f[8], (String) f[9], cliente, modelo, lineas,
                    (String) f[14], (Integer) f[15], (String) f[16], (LocalDate) f[17]));
            }
            return l;
        }
    }

 
    private Map<Integer, List<DetalleVenta>> detalles(Connection c, List<Object[]> filas) throws SQLException {
        Map<Integer, List<DetalleVenta>> m = new HashMap<>();
        StringJoiner ids = new StringJoiner(",");
        for (Object[] f : filas) if ("FAC".equals(f[3])) ids.add(String.valueOf(f[0]));
        if (ids.length() == 0) return m;
        String sql = "SELECT d.factura_id, d.producto_codigo, p.descripcion, d.cantidad, d.precio_unitario, d.tasa_itbis "
                   + "FROM DetalleVenta d JOIN Producto p ON p.codigo = d.producto_codigo "
                   + "WHERE d.factura_id IN (" + ids + ") ORDER BY d.factura_id, d.detalle_id";
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto p = new Producto(rs.getString("producto_codigo"), rs.getString("descripcion"), null, 0,
                        rs.getDouble("precio_unitario"), rs.getDouble("tasa_itbis"), 0);
                m.computeIfAbsent(rs.getInt("factura_id"), k -> new ArrayList<>()).add(new DetalleVenta(p, rs.getInt("cantidad")));
            }
        }
        return m;
    }


    public List<Secuencia> listarSecuencias() throws SQLException {
        String sql = "SELECT s.tipo_ecf, t.descripcion, s.prefijo, s.secuencia_actual, s.secuencia_maxima, s.fecha_vencimiento "
                   + "FROM SecuenciaNCF s JOIN TipoComprobante t ON t.codigo = s.tipo_ecf ORDER BY s.tipo_ecf";
        List<Secuencia> l = new ArrayList<>();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.sql.Date v = rs.getDate("fecha_vencimiento");
                l.add(new Secuencia(rs.getString("tipo_ecf"), rs.getString("descripcion"), rs.getString("prefijo"),
                    rs.getLong("secuencia_actual"), rs.getLong("secuencia_maxima"), v == null ? null : v.toLocalDate()));
            }
        }
        return l;
    }

 
    public String proximoEncf(String tipo) throws SQLException {
        for (Secuencia s : listarSecuencias()) if (s.tipo().equals(tipo)) return s.proximo();
        return null;
    }

    public Resumen resumen(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = "SELECT "
            + " SUM(CASE WHEN clase = 'FAC' AND estado_dgii <> 'ANULADO' THEN 1 ELSE 0 END) AS facturas,"
            + " SUM(CASE WHEN clase = 'FAC' AND estado_dgii <> 'ANULADO' THEN subtotal ELSE 0 END) AS subtotal,"
            + " SUM(CASE WHEN clase = 'FAC' AND estado_dgii <> 'ANULADO' THEN itbis ELSE 0 END) AS itbis,"
            + " SUM(CASE WHEN clase = 'FAC' AND estado_dgii <> 'ANULADO' THEN total ELSE 0 END) AS total,"
            + " SUM(CASE WHEN clase = 'NCR' AND estado_dgii <> 'ANULADO' THEN 1 ELSE 0 END) AS notas,"
            + " SUM(CASE WHEN clase = 'NCR' AND estado_dgii <> 'ANULADO' THEN total ELSE 0 END) AS total_notas,"
            + " SUM(CASE WHEN clase <> 'CIE' THEN 1 ELSE 0 END) AS ecf,"
            + " SUM(CASE WHEN clase <> 'CIE' AND estado_dgii = 'ACEPTADO' THEN 1 ELSE 0 END) AS aceptados,"
            + " SUM(CASE WHEN clase <> 'CIE' AND estado_dgii = 'PENDIENTE' THEN 1 ELSE 0 END) AS pendientes,"
            + " SUM(CASE WHEN clase <> 'CIE' AND estado_dgii = 'RECHAZADO' THEN 1 ELSE 0 END) AS rechazados,"
            + " SUM(CASE WHEN clase <> 'CIE' AND estado_dgii = 'ACEPTADO_COND' THEN 1 ELSE 0 END) AS condicionales,"
            + " SUM(CASE WHEN clase = 'CIE' THEN 1 ELSE 0 END) AS cierres "
            + "FROM ComprobanteFiscal WHERE fecha_emision >= ? AND fecha_emision < ?";
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(desde));
            ps.setDate(2, java.sql.Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Resumen(rs.getInt("facturas"), rs.getDouble("subtotal"), rs.getDouble("itbis"), rs.getDouble("total"),
                    rs.getInt("notas"), rs.getDouble("total_notas"), rs.getInt("ecf"), rs.getInt("aceptados"), rs.getInt("pendientes"),
                    rs.getInt("rechazados"), rs.getInt("condicionales"), rs.getInt("cierres") > 0);
            }
        }
    }

    public Resumen resumenDia(LocalDate dia) throws SQLException { return resumen(dia, dia.plusDays(1)); }


    public List<VentaDia> ventasPorDia(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = "SELECT fecha_emision, SUM(total) AS total, COUNT(*) AS facturas FROM ComprobanteFiscal "
                   + "WHERE clase = 'FAC' AND estado_dgii <> 'ANULADO' AND fecha_emision >= ? AND fecha_emision < ? GROUP BY fecha_emision";
        Map<LocalDate, VentaDia> m = new HashMap<>();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(desde));
            ps.setDate(2, java.sql.Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { LocalDate d = rs.getDate(1).toLocalDate(); m.put(d, new VentaDia(d, rs.getDouble(2), rs.getInt(3))); }
            }
        }
        List<VentaDia> l = new ArrayList<>();
        for (LocalDate d = desde; d.isBefore(hasta); d = d.plusDays(1)) l.add(m.getOrDefault(d, new VentaDia(d, 0, 0)));
        return l;
    }


    public List<ProductoVendido> masVendidos(LocalDate desde, LocalDate hasta, int n) throws SQLException {
        String sql = "SELECT TOP (" + Math.max(1, n) + ") p.codigo, p.descripcion, p.precio, p.stock, p.aplica_itbis, SUM(d.cantidad) AS unidades "
                   + "FROM DetalleVenta d JOIN ComprobanteFiscal cf ON cf.comprobante_id = d.factura_id "
                   + "JOIN Producto p ON p.codigo = d.producto_codigo "
                   + "WHERE cf.estado_dgii <> 'ANULADO' AND cf.fecha_emision >= ? AND cf.fecha_emision < ? "
                   + "GROUP BY p.codigo, p.descripcion, p.precio, p.stock, p.aplica_itbis ORDER BY unidades DESC";
        List<ProductoVendido> l = new ArrayList<>();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(desde));
            ps.setDate(2, java.sql.Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) l.add(new ProductoVendido(producto(rs), rs.getInt("unidades"))); }
        }
        return l;
    }
}
