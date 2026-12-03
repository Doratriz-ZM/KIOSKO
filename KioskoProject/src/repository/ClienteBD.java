package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.Cliente;


public class ClienteBD {

    public static final String CONSUMIDOR_FINAL = "CF";

    public void insertar(Cliente cl) throws SQLException {
        try (Connection c = ConexionBD.abrir()) {
            c.setAutoCommit(false);
            try {
                if (cl.getId() == null) cl.setId(Identificadores.siguiente(c, "C"));
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO Persona (persona_id, nombre, rnc) VALUES (?, ?, ?)")) {
                    ps.setString(1, cl.getId());
                    ps.setString(2, cl.getNombre());
                    ps.setString(3, vacioANulo(cl.getRncCedula()));
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO Cliente (persona_id, tipo_comprobante, direccion, telefono) VALUES (?, ?, ?, ?)")) {
                    ps.setString(1, cl.getId());
                    ps.setString(2, cl.getTipoComprobante());
                    ps.setString(3, vacioANulo(cl.getDireccion()));
                    ps.setString(4, vacioANulo(cl.getTelefono()));
                    ps.executeUpdate();
                }
                guardarCorreo(c, cl);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                cl.setId(null);
                throw traducir(e);
            }
        }
    }

    public void actualizar(Cliente cl) throws SQLException {
        try (Connection c = ConexionBD.abrir()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("UPDATE Persona SET nombre = ?, rnc = ? WHERE persona_id = ?")) {
                    ps.setString(1, cl.getNombre());
                    ps.setString(2, vacioANulo(cl.getRncCedula()));
                    ps.setString(3, cl.getId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE Cliente SET tipo_comprobante = ?, direccion = ?, telefono = ? WHERE persona_id = ?")) {
                    ps.setString(1, cl.getTipoComprobante());
                    ps.setString(2, vacioANulo(cl.getDireccion()));
                    ps.setString(3, vacioANulo(cl.getTelefono()));
                    ps.setString(4, cl.getId());
                    ps.executeUpdate();
                }
                guardarCorreo(c, cl);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw traducir(e);
            }
        }
    }


    public String idPorRnc(String rnc) throws SQLException {
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("SELECT persona_id FROM Persona WHERE rnc = ?")) {
            ps.setString(1, rnc);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString(1) : null; }
        }
    }


    static String consumidorFinal(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT TOP (1) p.persona_id FROM Persona p JOIN Cliente cl ON cl.persona_id = p.persona_id "
              + "WHERE p.rnc IS NULL AND (p.persona_id = ? OR UPPER(p.nombre) = 'CONSUMIDOR FINAL') ORDER BY CASE WHEN p.persona_id = ? THEN 0 ELSE 1 END")) {
            ps.setString(1, CONSUMIDOR_FINAL);
            ps.setString(2, CONSUMIDOR_FINAL);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getString(1); }
        }
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO Persona (persona_id, nombre, rnc) VALUES (?, 'Consumidor final', NULL)")) {
            ps.setString(1, CONSUMIDOR_FINAL); ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO Cliente (persona_id, tipo_comprobante) VALUES (?, '32')")) {
            ps.setString(1, CONSUMIDOR_FINAL); ps.executeUpdate();
        }
        return CONSUMIDOR_FINAL;
    }

    private static void guardarCorreo(Connection c, Cliente cl) throws SQLException {
        if (!Esquema.existe("ClienteContacto")) return;
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM ClienteContacto WHERE persona_id = ?")) {
            ps.setString(1, cl.getId()); ps.executeUpdate();
        }
        if (cl.getCorreo() == null || cl.getCorreo().isBlank()) return;
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO ClienteContacto (persona_id, correo) VALUES (?, ?)")) {
            ps.setString(1, cl.getId()); ps.setString(2, cl.getCorreo().trim()); ps.executeUpdate();
        }
    }

    private static String vacioANulo(String s) { return s == null || s.isBlank() ? null : s.trim(); }

    private static SQLException traducir(SQLException e) {
        String m = String.valueOf(e.getMessage()).toUpperCase();
        if (m.contains("UX_PERSONA_RNC") || m.contains("DUPLICATE") && m.contains("RNC")) return new SQLException("Ya existe una persona registrada con ese RNC o cédula.", e);
        if (m.contains("CK_PERSONA_RNC")) return new SQLException("El RNC debe tener 9 dígitos y la cédula 11.", e);
        return e;
    }
}
