package repository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import model.Empleado;
import model.Rol;


public class EmpleadoBD {

    private static final String SELECT = "SELECT p.persona_id, p.nombre, p.rnc, e.usuario, e.rol, e.telefono, e.correo, e.activo "
            + "FROM Empleado e JOIN Persona p ON p.persona_id = e.persona_id ";

    public List<Empleado> listar() throws SQLException {
        requerir();
        List<Empleado> l = new ArrayList<>();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(SELECT + "ORDER BY e.activo DESC, p.nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) l.add(empleado(rs));
        }
        return l;
    }

    public Empleado buscarPorUsuario(String usuario) throws SQLException {
        requerir();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(SELECT + "WHERE e.usuario = ?")) {
            ps.setString(1, usuario.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? empleado(rs) : null; }
        }
    }


    public Empleado administradorPrincipal() throws SQLException {
        requerir();
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(SELECT + "WHERE e.rol = 'ADMINISTRADOR' AND e.activo = 1 ORDER BY p.persona_id")) {
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? empleado(rs) : null; }
        }
    }

    public boolean claveCorrecta(String usuario, String clave) throws SQLException {
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("SELECT clave_hash FROM Empleado WHERE usuario = ?")) {
            ps.setString(1, usuario.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getString(1).trim().equalsIgnoreCase(hash(usuario, clave)); }
        }
    }

    public void insertar(Empleado e, String clave) throws SQLException {
        requerir();
        try (Connection c = ConexionBD.abrir()) {
            c.setAutoCommit(false);
            try {
                e.setId(Identificadores.siguiente(c, "E"));
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO Persona (persona_id, nombre, rnc) VALUES (?, ?, ?)")) {
                    ps.setString(1, e.getId()); ps.setString(2, e.getNombre());
                    ps.setString(3, e.getRncCedula() == null || e.getRncCedula().isBlank() ? null : e.getRncCedula());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO Empleado (persona_id, usuario, clave_hash, rol, telefono, correo, activo) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, e.getId()); ps.setString(2, e.getUsuario().toLowerCase()); ps.setString(3, hash(e.getUsuario(), clave));
                    ps.setString(4, e.getRol().name()); ps.setString(5, e.getTelefono()); ps.setString(6, e.getCorreo()); ps.setBoolean(7, e.isActivo());
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                e.setId(null);
                String m = String.valueOf(ex.getMessage()).toUpperCase();
                if (m.contains("USUARIO") && (m.contains("UNIQUE") || m.contains("DUPLICATE") || m.contains("UQ_"))) throw new SQLException("Ya existe el usuario " + e.getUsuario() + ".", ex);
                if (m.contains("UX_PERSONA_RNC")) throw new SQLException("Ya hay una persona registrada con esa cédula.", ex);
                throw ex;
            }
        }
    }

    public void actualizar(Empleado e) throws SQLException {
        try (Connection c = ConexionBD.abrir()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("UPDATE Persona SET nombre = ? WHERE persona_id = ?")) {
                    ps.setString(1, e.getNombre()); ps.setString(2, e.getId()); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE Empleado SET rol = ?, telefono = ?, correo = ?, activo = ? WHERE persona_id = ?")) {
                    ps.setString(1, e.getRol().name()); ps.setString(2, e.getTelefono()); ps.setString(3, e.getCorreo());
                    ps.setBoolean(4, e.isActivo()); ps.setString(5, e.getId());
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public void cambiarClave(String usuario, String nueva) throws SQLException {
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("UPDATE Empleado SET clave_hash = ?, fecha_clave = CURRENT_TIMESTAMP WHERE usuario = ?")) {
            ps.setString(1, hash(usuario, nueva)); ps.setString(2, usuario.toLowerCase()); ps.executeUpdate();
        }
    }


    public static String hash(String usuario, String clave) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(("kiosko|" + usuario.trim().toLowerCase() + "|" + (clave == null ? "" : clave)).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Empleado empleado(ResultSet rs) throws SQLException {
        Rol rol;
        try { rol = Rol.valueOf(rs.getString("rol").trim()); } catch (IllegalArgumentException ex) { rol = Rol.CAJERO; }
        return new Empleado(rs.getString("persona_id"), rs.getString("nombre"), rs.getString("rnc"), rs.getString("usuario"), rol,
                rs.getString("telefono"), rs.getString("correo"), rs.getBoolean("activo"));
    }

    private static void requerir() throws SQLException {
        if (!Esquema.existe("Empleado")) throw Esquema.faltaScript("Empleado");
    }
}
