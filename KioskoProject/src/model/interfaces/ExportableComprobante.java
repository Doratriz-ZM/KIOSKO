package model.interfaces;

import java.io.File;

// interfaz para comprobantes que se pueden exportar
public interface ExportableComprobante {

	// devuelve el comprobante en formato XML como texto
	String exportarXML();

	// guarda el comprobante en un archivo
	void exportarPDF(File destino);
}
