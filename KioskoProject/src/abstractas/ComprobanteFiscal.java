package abstractas;

import java.time.LocalDate;

public abstract class ComprobanteFiscal {

	protected String numeroNCF;
	protected LocalDate fechaEmision;
	protected double montoTotal;

	public ComprobanteFiscal(String numeroNCF, LocalDate fechaEmision) {
		this.numeroNCF = numeroNCF;
		this.fechaEmision = fechaEmision;
	}

	public String getNumeroNCF() {
		return numeroNCF;
	}

	public LocalDate getFechaEmision() {
		return fechaEmision;
	}

	public double getMontoTotal() {
		return montoTotal;
	}

	public abstract double calcularTotal();
}