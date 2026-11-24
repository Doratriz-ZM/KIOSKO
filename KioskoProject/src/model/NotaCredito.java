package model;

import java.time.LocalDate;

import abstractas.ComprobanteFiscal;

public class NotaCredito extends ComprobanteFiscal {

	private String motivo;

	public NotaCredito(String ncf, LocalDate fecha, String motivo, double monto) {

		super(ncf, fecha);
		this.motivo = motivo;
		this.montoTotal = monto;
	}

	@Override
	public double calcularTotal() {
		return montoTotal;
	}

	public String getMotivo() {
		return motivo;
	}
}