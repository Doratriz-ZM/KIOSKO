package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


final class Identificadores {
    private Identificadores() {}

    static String siguiente(Connection c, String prefijo) throws SQLException {
        int max = 0;
        try (PreparedStatement ps = c.prepareStatement("SELECT persona_id FROM Persona WHERE persona_id LIKE ?")) {
            ps.setString(1, prefijo + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String resto = rs.getString(1).substring(prefijo.length());
                    if (resto.matches("\\d{1,9}")) max = Math.max(max, Integer.parseInt(resto));
                }
            }
        }
        return prefijo + String.format("%03d", max + 1);
    }
}
