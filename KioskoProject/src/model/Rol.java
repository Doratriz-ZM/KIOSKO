package model;


public enum Rol {

	ADMINISTRADOR("Administrador", "Todo: ventas, inventario, reportes, ajustes y usuarios"),
	SUPERVISOR("Supervisor", "Ventas, notas de crédito, inventario, reportes y cierres"),
	CAJERO("Cajero", "Vender, facturar y consultar clientes y productos");

	private final String etiqueta;
	private final String permisos;

	Rol(String etiqueta, String permisos) {
		this.etiqueta = etiqueta;
		this.permisos = permisos;
	}

	public String getEtiqueta() {
		return etiqueta;
	}

	public String getPermisos() {
		return permisos;
	}

	public boolean puedeAdministrar() {
		return this == ADMINISTRADOR;
	}

	public boolean puedeSupervisar() {
		return this != CAJERO;
	}
}
