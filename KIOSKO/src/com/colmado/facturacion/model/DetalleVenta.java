package com.colmado.facturacion.model;

public class DetalleVenta {
	
	private Producto producto;
	private int cantidad;
	private double precioUnitario;
	private double itbis;
	
	
	public DetalleVenta(Producto producto, int cantidad,
			double precioUnitario, double itbis) {
		
		this.producto = producto;
		this.cantidad = cantidad;
		this.precioUnitario = precioUnitario;
		this.itbis = itbis;
		
	}
	
	// Calcular subtotal
	
	public double calcularSubtotal() {
		return cantidad * precioUnitario;
	}
	
	// Calcular itbis
	
	public double calcularITBIS() {
		return calcularSubtotal() * (itbis / 100);
	}
	
	// calcular total
	
	public double calcularTotal() {
		return calcularSubtotal() +  calcularITBIS();
	}
	
	// get y set
	
	public Producto getProducto() {
		return producto;
	}
	
	public void setProducto(Producto producto) {
		this.producto = producto;
	}
	
	public int getCantidad() {
		return cantidad;
	}
	
	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
	}
	
	public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public double getItbis() {
        return itbis;
    }

    public void setItbis(double itbis) {
        this.itbis = itbis;
    }

}
