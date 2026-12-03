package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;


public class SecuenciaBD {


    public Map<String, String> tipos() throws SQLException {
        Map<String, String> m = new LinkedHashMap<>();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("SELECT codigo, descripcion FROM TipoComprobante WHERE activo = 1 ORDER BY codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) m.put(rs.getString(1), rs.getString(2));
        }
        return m;
    }


    public static String siguienteDirecto(String tipo) {
        String sql = "UPDATE SecuenciaNCF WITH (UPDLOCK, HOLDLOCK) SET secuencia_actual = secuencia_actual + 1 "
                   + "OUTPUT inserted.prefijo, inserted.secuencia_actual "
                   + "WHERE tipo_ecf = ? AND secuencia_actual < secuencia_maxima "
                   + "AND (fecha_vencimiento IS NULL OR fecha_vencimiento >= CAST(GETDATE() AS DATE))";
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalStateException("Secuencia e-NCF " + tipo + " agotada, vencida o no configurada. Agrega un rango en Ajustes.");
                return rs.getString(1).trim() + tipo + String.format("%010d", rs.getLong(2));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo generar el e-NCF: " + e.getMessage(), e);
        }
    }


    public void guardarRango(String tipo, long desde, long hasta, LocalDate vence) throws SQLException {
        try (Connection c = ConexionBD.abrir()) {
            c.setAutoCommit(false);
            try {
                Long actual = null;
                try (PreparedStatement ps = c.prepareStatement("SELECT secuencia_actual FROM SecuenciaNCF WHERE tipo_ecf = ?")) {
                    ps.setString(1, tipo);
                    try (ResultSet rs = ps.executeQuery()) { if (rs.next()) actual = rs.getLong(1); }
                }
                long nuevoActual = Math.max(actual == null ? 0 : actual, desde - 1);
                if (nuevoActual > hasta) throw new SQLException("La secuencia de " + tipo + " ya va por " + actual + "; el rango debe terminar después de ese número.");
                String sql = actual == null
                    ? "INSERT INTO SecuenciaNCF (secuencia_actual, secuencia_maxima, fecha_vencimiento, tipo_ecf, prefijo) VALUES (?, ?, ?, ?, 'E')"
                    : "UPDATE SecuenciaNCF SET secuencia_actual = ?, secuencia_maxima = ?, fecha_vencimiento = ? WHERE tipo_ecf = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setLong(1, nuevoActual);
                    ps.setLong(2, hasta);
                    ps.setDate(3, vence == null ? null : java.sql.Date.valueOf(vence));
                    ps.setString(4, tipo);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
