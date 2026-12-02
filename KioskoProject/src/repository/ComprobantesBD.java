package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import model.CierreConsolidadoColmado;
import model.Cliente;
import model.DetalleVenta;
import model.EstadoDGII;
import model.FacturaElectronica;
import model.NotaCredito;
import model.abstractas.ComprobanteFiscal;


public class ComprobantesBD implements RepositorioComprobantes {

    @Override
    public void guardarComprobante(ComprobanteFiscal comp) {
        try (Connection c = ConexionBD.abrir()) {
            c.setAutoCommit(false);
            try {
                if (comp instanceof FacturaElectronica f) guardarFactura(c, f);
                else if (comp instanceof NotaCredito n) guardarNota(c, n);
                else if (comp instanceof CierreConsolidadoColmado ci) guardarCierre(c, ci);
                else throw new SQLException("Tipo de comprobante no soportado: " + comp.getClass().getSimpleName());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                comp.setId(null);
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException(traducir(e), e);
        }
    }

    @Override
    public void actualizarEstado(ComprobanteFiscal comp) {
        try (Connection c = ConexionBD.abrir();
             PreparedStatement ps = c.prepareStatement(comp.getId() != null
                 ? "UPDATE ComprobanteFiscal SET estado_dgii = ? WHERE comprobante_id = ?"
                 : "UPDATE ComprobanteFiscal SET estado_dgii = ? WHERE encf = ?")) {
            ps.setString(1, estadoBD(comp.getEstado()));
            if (comp.getId() != null) ps.setInt(2, comp.getId()); else ps.setString(2, comp.getEncf());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo guardar el estado DGII: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ComprobanteFiscal> listarComprobantes() {
        try {
            List<ComprobanteFiscal> l = new ArrayList<>();
            List<AlmacenDatos.ComprobanteRegistro> rs = new AlmacenDatos().listarComprobantes();
            for (int i = rs.size() - 1; i >= 0; i--) if (rs.get(i).comprobante() != null) l.add(rs.get(i).comprobante());
            return l;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron leer los comprobantes: " + e.getMessage(), e);
        }
    }

    public List<FacturaElectronica> facturasSinCierre(LocalDate fecha) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT f.comprobante_id FROM FacturaElectronica f JOIN ComprobanteFiscal cf ON cf.comprobante_id = f.comprobante_id "
                   + "WHERE cf.fecha_emision = ? AND cf.tipo_ecf = '32' AND f.cierre_id IS NULL AND cf.estado_dgii NOT IN ('ANULADO', 'RECHAZADO')";
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) ids.add(rs.getInt(1)); }
        }
        List<FacturaElectronica> l = new ArrayList<>();
        for (AlmacenDatos.ComprobanteRegistro r : new AlmacenDatos().listarComprobantes(fecha, fecha.plusDays(1)))
            if (ids.contains(r.id()) && r.comprobante() instanceof FacturaElectronica f) l.add(f);
        return l;
    }

    public boolean existeCierre(LocalDate fecha) throws SQLException {
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM CierreConsolidadoColmado WHERE fecha_cierre = ?")) {
            ps.setDate(1, java.sql.Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        }
    }


    private void guardarFactura(Connection c, FacturaElectronica f) throws SQLException {
        Cliente cl = f.getCliente();
        String clienteId = cl == null || cl.getId() == null ? ClienteBD.consumidorFinal(c) : cl.getId();
        int id = insertarCabecera(c, f, f.getTipoEcf(), "FAC");
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO FacturaElectronica (comprobante_id, cliente_id) VALUES (?, ?)")) {
            ps.setInt(1, id); ps.setString(2, clienteId); ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO DetalleVenta (factura_id, producto_codigo, cantidad, precio_unitario, tasa_itbis) VALUES (?, ?, ?, ?, ?)");
             PreparedStatement st = c.prepareStatement("UPDATE Producto SET stock = stock - ? WHERE codigo = ? AND stock >= ?")) {
            for (DetalleVenta d : f.getDetalles()) {
                ps.setInt(1, id);
                ps.setString(2, d.getProducto().getCodigo());
                ps.setInt(3, d.getCantidad());
                ps.setBigDecimal(4, Montos.dinero(d.getProducto().getPrecioVenta()));
                ps.setBigDecimal(5, Montos.dinero(d.getProducto().getItbis()));
                ps.executeUpdate();
                st.setInt(1, d.getCantidad()); st.setString(2, d.getProducto().getCodigo()); st.setInt(3, d.getCantidad());
                if (st.executeUpdate() == 0) throw new SQLException("Sin stock suficiente de " + d.getProducto().getNombre() + ".");
            }
        }
        f.setId(id);
    }

    private void guardarNota(Connection c, NotaCredito n) throws SQLException {
        FacturaElectronica origen = n.getFacturaOrigen();
        if (origen == null || origen.getId() == null) throw new SQLException("La nota de crédito no tiene la factura de origen guardada.");
        int id = insertarCabecera(c, n, "34", "NCR");
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO NotaCredito (comprobante_id, factura_origen_id, motivo) VALUES (?, ?, ?)")) {
            ps.setInt(1, id); ps.setInt(2, origen.getId()); ps.setString(3, n.getMotivo()); ps.executeUpdate();
        }

        try (PreparedStatement st = c.prepareStatement("UPDATE Producto SET stock = stock + ? WHERE codigo = ?")) {
            for (DetalleVenta d : origen.getDetalles()) {
                st.setInt(1, d.getCantidad()); st.setString(2, d.getProducto().getCodigo()); st.executeUpdate();
            }
        }
        n.setId(id);
    }

    private void guardarCierre(Connection c, CierreConsolidadoColmado ci) throws SQLException {
        int id = insertarCabecera(c, ci, null, "CIE");
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO CierreConsolidadoColmado (comprobante_id, fecha_cierre, total_ventas) VALUES (?, ?, ?)")) {
            ps.setInt(1, id);
            ps.setDate(2, java.sql.Date.valueOf(ci.getFechaCierre()));
            ps.setBigDecimal(3, Montos.dinero(ci.getSubtotal()).add(Montos.dinero(ci.getItbis())));
            ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement("UPDATE FacturaElectronica SET cierre_id = ? WHERE comprobante_id = ?")) {
            for (FacturaElectronica f : ci.getFacturas()) {
                if (f.getId() == null) continue;
                ps.setInt(1, id); ps.setInt(2, f.getId()); ps.executeUpdate();
            }
        }
        ci.setId(id);
    }

    private int insertarCabecera(Connection c, ComprobanteFiscal comp, String tipo, String clase) throws SQLException {
        String sql = "INSERT INTO ComprobanteFiscal (encf, tipo_ecf, clase, fecha_emision, subtotal, itbis, total, estado_dgii) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            var sub = Montos.dinero(comp.getSubtotal());
            var itb = Montos.dinero(comp.getItbis());
            ps.setString(1, comp.getEncf());
            ps.setString(2, tipo);
            ps.setString(3, clase);
            ps.setDate(4, java.sql.Date.valueOf(comp.getFechaEmision()));
            ps.setBigDecimal(5, sub);
            ps.setBigDecimal(6, itb);
            ps.setBigDecimal(7, sub.add(itb));   
            ps.setString(8, estadoBD(comp.getEstado()));
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (!k.next()) throw new SQLException("La base no devolvió el id del comprobante.");
                return k.getInt(1);
            }
        }
    }


    public static String estadoBD(EstadoDGII e) {
        if (e == null) return "PENDIENTE";
        return switch (e) {
            case PROCESANDO -> "PENDIENTE";
            case CONDICIONAL -> "ACEPTADO_COND";
            default -> e.name();
        };
    }

    private static String traducir(SQLException e) {
        String m = String.valueOf(e.getMessage());
        if (m.toUpperCase().contains("UQ_CIERRE_FECHA")) return "Ya existe un cierre para esa fecha.";
        if (m.toUpperCase().contains("UX_CF_ENCF")) return "Ese e-NCF ya fue usado. Revisa la secuencia en Ajustes.";
        return m;
    }
}
