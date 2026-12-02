package Service;

import java.sql.SQLException;

import model.Producto;
import repository.AlmacenDatos;
import repository.ProductoBD;


public class ProductoService {

    private final ProductoBD bd = new ProductoBD();
    private final AlmacenDatos lectura = new AlmacenDatos();

    public void guardar(Producto p, boolean nuevo) throws SQLException {
        validar(p);
        if (nuevo) {
            if (lectura.buscarProducto(p.getCodigo()) != null) throw new IllegalArgumentException("Ya existe un producto con el código " + p.getCodigo() + ".");
            bd.insertar(p);
        } else {
            bd.actualizar(p);
        }
    }


    public int ajustarStock(Producto p, int tipo, int cantidad) throws SQLException {
        if (cantidad < 0) throw new IllegalArgumentException("La cantidad no puede ser negativa.");
        if (tipo != 2 && cantidad == 0) throw new IllegalArgumentException("Escribe la cantidad del movimiento.");
        Producto actual = lectura.buscarProducto(p.getCodigo());
        if (actual == null) throw new IllegalArgumentException("El producto ya no existe.");
        int stock = switch (tipo) {
            case 0 -> actual.getStockDisponible() + cantidad;
            case 1 -> actual.getStockDisponible() - cantidad;
            default -> cantidad;
        };
        if (stock < 0) throw new IllegalArgumentException("No puedes sacar " + cantidad + ": solo hay " + actual.getStockDisponible() + " unidades.");
        bd.cambiarStock(p.getCodigo(), stock);
        p.setStockDisponible(stock);
        return stock;
    }

    public void eliminar(Producto p) throws SQLException {
        if (bd.tieneVentas(p.getCodigo()))
            throw new IllegalStateException(p.getNombre() + " ya aparece en facturas y no se puede borrar. Pon su stock en 0 para dejar de venderlo.");
        bd.eliminar(p.getCodigo());
    }

    private static void validar(Producto p) {
        if (p.getCodigo() == null || p.getCodigo().isBlank()) throw new IllegalArgumentException("El código es obligatorio.");
        if (p.getCodigo().length() > 20) throw new IllegalArgumentException("El código admite hasta 20 caracteres.");
        if (p.getNombre() == null || p.getNombre().isBlank()) throw new IllegalArgumentException("La descripción es obligatoria.");
        if (p.getPrecioVenta() < 0) throw new IllegalArgumentException("El precio no puede ser negativo.");
        if (p.getStockDisponible() < 0) throw new IllegalArgumentException("El stock no puede ser negativo.");
    }
}
