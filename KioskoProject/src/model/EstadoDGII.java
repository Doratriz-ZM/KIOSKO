package model;

// estados del comprobante en la DGII
public enum EstadoDGII {

	ACEPTADO("Aceptado"),
	PROCESANDO("Procesando"),
	RECHAZADO("Rechazado"),
	CONDICIONAL("Condicional"),
	ANULADO("Anulado");

	// texto que se muestra en la pantalla
	private final String etiqueta;

	EstadoDGII(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	public String getEtiqueta() {
		return etiqueta;
	}
}
