package model;


public enum EstadoDGII {

	ACEPTADO("Aceptado"),
	PROCESANDO("Procesando"),
	RECHAZADO("Rechazado"),
	CONDICIONAL("Condicional"),
	ANULADO("Anulado");


	private final String etiqueta;

	EstadoDGII(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	public String getEtiqueta() {
		return etiqueta;
	}
}
