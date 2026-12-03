package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import model.Producto;



public class ProductoBD {

    public void insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO Producto (codigo, descripcion, precio, stock, aplica_itbis) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setBigDecimal(3, Montos.dinero(p.getPrecioVenta()));
            ps.setInt(4, p.getStockDisponible());
            ps.setBoolean(5, p.getItbis() > 0);
            ps.executeUpdate();
        }
    }

    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE Producto SET descripcion = ?, precio = ?, stock = ?, aplica_itbis = ? WHERE codigo = ?";
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setBigDecimal(2, Montos.dinero(p.getPrecioVenta()));
            ps.setInt(3, p.getStockDisponible());
            ps.setBoolean(4, p.getItbis() > 0);
            ps.setString(5, p.getCodigo());
            if (ps.executeUpdate() == 0) throw new SQLException("El producto " + p.getCodigo() + " ya no existe.");
        }
    }

    public void cambiarStock(String codigo, int stock) throws SQLException {
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("UPDATE Producto SET stock = ? WHERE codigo = ?")) {
            ps.setInt(1, stock);
            ps.setString(2, codigo);
            if (ps.executeUpdate() == 0) throw new SQLException("El producto " + codigo + " ya no existe.");
        }
    }


    public boolean tieneVentas(String codigo) throws SQLException {
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM DetalleVenta WHERE producto_codigo = ?")) {
            ps.setString(1, codigo);
            try (var rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        }
    }

    public void eliminar(String codigo) throws SQLException {
        try (Connection c = ConexionBD.abrir(); PreparedStatement ps = c.prepareStatement("DELETE FROM Producto WHERE codigo = ?")) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }
}
