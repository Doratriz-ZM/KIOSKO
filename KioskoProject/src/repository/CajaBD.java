package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.Caja;
import model.Empleado;
import model.Turno;


public class CajaBD {

    public List<Caja> listarCajas() throws SQLException {
        requerir();
        List<Caja> l = new ArrayList<>();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("SELECT caja_id, nombre, activa FROM Caja WHERE activa = 1 ORDER BY caja_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) l.add(new Caja(rs.getInt(1), rs.getString(2), rs.getBoolean(3)));
        }
        return l;
    }

    public Caja agregarCaja(String nombre) throws SQLException {
        requerir();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("INSERT INTO Caja (nombre) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre.trim());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return new Caja(k.getInt(1), nombre.trim(), true); }
        }
    }


    public Turno turnoAbierto(Caja caja) throws SQLException {
        requerir();
        String sql = "SELECT t.turno_id, t.empleado_id, p.nombre, t.apertura, t.fondo_inicial FROM Turno t "
                   + "JOIN Persona p ON p.persona_id = t.empleado_id WHERE t.caja_id = ? AND t.cierre IS NULL";
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, caja.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Turno(rs.getInt(1), caja, rs.getString(2), rs.getString(3), rs.getTimestamp(4).toLocalDateTime(), null, rs.getDouble(5));
            }
        }
    }

    public Turno abrirTurno(Caja caja, Empleado e, double fondoInicial) throws SQLException {
        requerir();
        LocalDateTime ahora = LocalDateTime.now().withNano(0);
        try (Connection c = ConexionBD.abrir();
             PreparedStatement ps = c.prepareStatement("INSERT INTO Turno (caja_id, empleado_id, apertura, fondo_inicial) VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, caja.getId()); ps.setString(2, e.getId()); ps.setTimestamp(3, Timestamp.valueOf(ahora));
            ps.setBigDecimal(4, Montos.dinero(fondoInicial));
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return new Turno(k.getInt(1), caja, e.getId(), e.getNombre(), ahora, null, fondoInicial); }
        }
    }

    public void cerrarTurno(Turno t) throws SQLException {
        String sql = "UPDATE Turno SET cierre = ?, total_ventas = ?, efectivo_contado = ?, diferencia = ?, observaciones = ? WHERE turno_id = ? AND cierre IS NULL";
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(t.getCierre().withNano(0)));
            ps.setBigDecimal(2, Montos.dinero(t.getTotalVentas()));
            ps.setBigDecimal(3, Montos.dinero(t.getEfectivoContado()));
            ps.setBigDecimal(4, Montos.dinero(t.getDiferencia()));
            ps.setString(5, t.getObservaciones() == null || t.getObservaciones().isBlank() ? null : t.getObservaciones().trim());
            ps.setInt(6, t.getId());
            if (ps.executeUpdate() == 0) throw new SQLException("El turno ya estaba cerrado.");
        }
    }

    public boolean registraComprobantes() { return Esquema.existe("TurnoComprobante"); }

    public void vincular(int turnoId, int comprobanteId) throws SQLException {
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("INSERT INTO TurnoComprobante (turno_id, comprobante_id) VALUES (?, ?)")) {
            ps.setInt(1, turnoId);
            ps.setInt(2, comprobanteId);
            ps.executeUpdate();
        }
    }

    public double[] resumenTurno(int turnoId) throws SQLException {
        String sql = "SELECT cf.clase, COUNT(*), SUM(cf.subtotal), SUM(cf.itbis), SUM(cf.total) FROM TurnoComprobante tc "
                   + "JOIN ComprobanteFiscal cf ON cf.comprobante_id = tc.comprobante_id "
                   + "WHERE tc.turno_id = ? AND cf.estado_dgii NOT IN ('ANULADO', 'RECHAZADO') GROUP BY cf.clase";
        double[] r = new double[5];
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, turnoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if ("FAC".equals(rs.getString(1))) { r[0] = rs.getInt(2); r[1] = rs.getDouble(3); r[2] = rs.getDouble(4); }
                    else if ("NCR".equals(rs.getString(1))) { r[3] = rs.getInt(2); r[4] = rs.getDouble(5); }
                }
            }
        }
        return r;
    }

    private static void requerir() throws SQLException {
        if (!Esquema.existe("Turno")) throw Esquema.faltaScript("Caja/Turno");
    }
}
