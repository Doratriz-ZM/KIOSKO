package model;

public class DetalleVenta {

	private Producto producto;
	private int cantidad;

	public DetalleVenta(Producto producto, int cantidad) {
		this.producto = producto;
		this.cantidad = cantidad;
	}

	public Producto getProducto() {
		return producto;
	}

	public int getCantidad() {
		return cantidad;
	}

	public double getSubtotal() {
		return producto.getPrecioVenta() * cantidad;
	}

	public double getITBIS() {
		return getSubtotal() * (producto.getItbis() / 100);
	}

	public double getTotal() {
		return getSubtotal() + getITBIS();
	}
}