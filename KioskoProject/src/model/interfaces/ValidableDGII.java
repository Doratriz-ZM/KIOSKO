package model.interfaces;

// interfaz para comprobantes que se validan con la DGII
public interface ValidableDGII {

	// revisa si el comprobante cumple las reglas basicas
	boolean validarDGII();

	// devuelve el estado en texto para mostrar en pantalla
	String getEstadoDGII();
}
