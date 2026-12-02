package model.abstractas;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.time.LocalDate;

import model.EstadoDGII;
import model.interfaces.ExportableComprobante;
import model.interfaces.ValidableDGII;

// clase base de todos los comprobantes fiscales
public abstract class ComprobanteFiscal implements ValidableDGII, ExportableComprobante {

	// numero del comprobante (e-NCF)
	protected String encf;
	// id en la base de datos (null mientras no se guarde)
	protected Integer id;
	// fecha de emision (campo fecha_emision de la base de datos)
	protected LocalDate fechaEmision;
	// fecha en que se envio a la DGII
	protected LocalDate fechaEnvio;
	// estado en la DGII
	protected EstadoDGII estado;
	// montos
	protected double subtotal;
	protected double itbis;
	protected double total;

	public ComprobanteFiscal(String encf, LocalDate fechaEmision) {
		this.encf = encf;
		this.fechaEmision = fechaEmision;
		// al principio el envio es igual a la emision
		this.fechaEnvio = fechaEmision;
		// si todavia no hay respuesta de la DGII
		this.estado = EstadoDGII.PROCESANDO;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getEncf() {
		return encf;
	}

	public LocalDate getFechaEmision() {
		return fechaEmision;
	}

	public LocalDate getFechaEnvio() {
		return fechaEnvio;
	}

	// cambia la fecha de envio cuando se manda a la DGII
	public void setFechaEnvio(LocalDate fechaEnvio) {
		this.fechaEnvio = fechaEnvio;
	}

	public EstadoDGII getEstado() {
		return estado;
	}

	// lo usa el modulo que recibe la respuesta de la DGII
	public void setEstado(EstadoDGII estado) {
		this.estado = estado;
	}

	public double getSubtotal() {
		return subtotal;
	}

	public double getItbis() {
		return itbis;
	}

	public double getTotal() {
		return total;
	}

	// monto para mostrar en listas (en las notas de credito se sobrescribe para que sea negativo)
	public double getMontoConSigno() {
		return total;
	}

	// cada hija calcula sus montos a su manera
	public abstract void calcularTotales();

	// revisa que el e-NCF tenga la forma E + tipo 31 32 o 34 + 10 digitos
	// revision local
	@Override
	public boolean validarDGII() {
		return encf != null && encf.matches("E(31|32|34)\\d{10}");
	}

	@Override
	public String getEstadoDGII() {
		return estado.getEtiqueta();
	}

	// XML
	@Override
	public String exportarXML() {
		return """
				<ComprobanteFiscal>
				  <eNCF>%s</eNCF>
				  <FechaEmision>%s</FechaEmision>
				  <Subtotal>%.2f</Subtotal>
				  <ITBIS>%.2f</ITBIS>
				  <Total>%.2f</Total>
				</ComprobanteFiscal>
				""".formatted(encf, fechaEmision, subtotal, itbis, total);
	}

	// guarda un resumen en texto plano
	@Override
	public void exportarPDF(File destino) {
		try {
			Files.writeString(destino.toPath(), resumenTexto());
		} catch (IOException e) {
			// si falla la escritura se lanza como error
			throw new UncheckedIOException(e);
		}
	}

	// texto que se guarda en el archivo
	protected String resumenTexto() {
		return "e-NCF: " + encf + "\nFecha: " + fechaEmision
				+ "\nSubtotal: " + subtotal + "\nITBIS: " + itbis + "\nTotal: " + total + "\n";
	}

	// redondea a 2 decimales
	protected static double redondear(double valor) {
		return Math.round(valor * 100.0) / 100.0;
	}
}
