package model;

import java.time.LocalDate;

public class Producto {

	private String codigo;
	private String nombre;
	private String categoria;
	private double precioCompra;
	private double precioVenta;
	private double itbis;
	private int stockDisponible;
	private LocalDate fechaVencimiento;

	// Constructor sin fecha de vencimiento
	public Producto
		   (String codigo, 
			String nombre, 
			String categoria, 
			double precioCompra, 
			double precioVenta,
			double itbis,
			int stockDisponible) {

		this.codigo = codigo;
		this.nombre = nombre;
		this.categoria = categoria;
		this.precioCompra = precioCompra;
		this.precioVenta = precioVenta;
		this.itbis = itbis;
		this.stockDisponible = stockDisponible;
	}

	// Constructor con fecha de vencimiento
	public Producto
	       (String codigo, 
			String nombre, 
			String categoria, 
			double precioCompra, 
			double precioVenta,
			double itbis,
			int stockDisponible, 
			LocalDate fechaVencimiento) {

		this.codigo = codigo;
		this.nombre = nombre;
		this.categoria = categoria;
		this.precioCompra = precioCompra;
		this.precioVenta = precioVenta;
		this.itbis = itbis;
		this.stockDisponible = stockDisponible;
		this.fechaVencimiento = fechaVencimiento;
	}

	// Getters y Setters
	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public double getPrecioCompra() {
		return precioCompra;
	}

	public void setPrecioCompra(double precioCompra) {
		this.precioCompra = precioCompra;
	}

	public double getPrecioVenta() {
		return precioVenta;
	}

	public void setPrecioVenta(double precioVenta) {
		this.precioVenta = precioVenta;
	}

	public int getStockDisponible() {
		return stockDisponible;
	}

	public void setStockDisponible(int stockDisponible) {
		this.stockDisponible = stockDisponible;
	}

	public LocalDate getFechaVencimiento() {
		return fechaVencimiento;
	}

	public void setFechaVencimiento(LocalDate fechaVencimiento) {
		this.fechaVencimiento = fechaVencimiento;
	}

	public double getItbis() {
		return itbis;
	}

	public void setItbis(double itbis) {
		this.itbis = itbis;
	}

	// Métodos de inventario
	public void aumentarStock(int cantidad) {
		if (cantidad > 0) {
			stockDisponible += cantidad;
		}
	}

	public boolean disminuirStock(int cantidad) {
		if (cantidad > 0 && stockDisponible >= cantidad) {
			stockDisponible -= cantidad;
			return true;
		}
		return false;
	}

	public double calcularPrecioConITBIS() {
		return precioVenta + (precioVenta * (itbis / 100));
	}

	// Registrar salida de inventario
	public boolean salidaInventario(int cantidad) {
		if (cantidad > 0 && stockDisponible >= cantidad) {
			stockDisponible -= cantidad;
			return true;
		}
		return false;
	}

	// Verificar disponibilidad
	public boolean tieneStock(int cantidad) {
		return stockDisponible >= cantidad;
	}

	// Calcular ITBIS del producto
	public double calcularITBIS() {
		return precioVenta * (itbis / 100);
	}

	// Calcular precio total con ITBIS
	public double calcularPrecioFinal() {
		return precioVenta + calcularITBIS();
	}

	@Override
	public String toString() {
		return "Producto{" 				+ 
				"codigo ='" 			+ codigo 			+ '\'' + 
				", nombre ='" 			+ nombre 			+ '\'' +
				", categoria ='" 		+ categoria 		+ '\'' + 
				", precioCompra =" 		+ precioCompra 		+ 
				", precioVenta =" 		+ precioVenta 		+ 
				", stockDisponible =" 	+ stockDisponible 	+ 
				", fechaVencimiento =" 	+ fechaVencimiento 	+ 
				", itbis =" 			+ itbis 			+ '}';
	}
}