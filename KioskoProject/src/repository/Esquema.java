package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;



public final class Esquema {

    private static final Map<String, Boolean> cache = new HashMap<>();

    private Esquema() {}

    public static synchronized boolean existe(String tabla) {
        Boolean b = cache.get(tabla.toUpperCase());
        if (b != null) return b;
        try (Connection c = ConexionBD.abrir();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE UPPER(TABLE_NAME) = ?")) {
            ps.setString(1, tabla.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) { b = rs.next() && rs.getInt(1) > 0; }
        } catch (SQLException e) {
            return false;   
        }
        cache.put(tabla.toUpperCase(), b);
        return b;
    }

    public static synchronized void olvidar() { cache.clear(); }


    public static SQLException faltaScript(String tabla) {
        return new SQLException("La tabla " + tabla + " no existe. Ejecuta el script kiosko_usuarios.sql en la base Kiosko.");
    }
}
