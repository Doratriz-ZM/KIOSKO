package model;

import java.time.LocalDateTime;


public class Turno {

	private final int id;
	private final Caja caja;
	private final String empleadoId;
	private final String empleadoNombre;
	private final LocalDateTime apertura;
	private LocalDateTime cierre;
	private double fondoInicial;
	private double totalVentas;
	private double efectivoContado;
	private String observaciones;

	public Turno(int id, Caja caja, String empleadoId, String empleadoNombre, LocalDateTime apertura,
			LocalDateTime cierre, double fondoInicial) {
		this.id = id;
		this.caja = caja;
		this.empleadoId = empleadoId;
		this.empleadoNombre = empleadoNombre;
		this.apertura = apertura;
		this.cierre = cierre;
		this.fondoInicial = fondoInicial;
	}

	public int getId() {
		return id;
	}

	public Caja getCaja() {
		return caja;
	}

	public String getEmpleadoId() {
		return empleadoId;
	}

	public String getEmpleadoNombre() {
		return empleadoNombre;
	}

	public LocalDateTime getApertura() {
		return apertura;
	}

	public LocalDateTime getCierre() {
		return cierre;
	}

	public boolean estaAbierto() {
		return cierre == null;
	}

	public double getFondoInicial() {
		return fondoInicial;
	}

	public double getTotalVentas() {
		return totalVentas;
	}

	public double getEfectivoContado() {
		return efectivoContado;
	}

	public String getObservaciones() {
		return observaciones;
	}


	public void cerrar(double totalVentas, double efectivoContado, String observaciones) {
		this.totalVentas = totalVentas;
		this.efectivoContado = efectivoContado;
		this.observaciones = observaciones;
		this.cierre = LocalDateTime.now();
	}

	public double getEsperado() {
		return fondoInicial + totalVentas;
	}

	public double getDiferencia() {
		return Math.round((efectivoContado - getEsperado()) * 100) / 100.0;
	}
}
