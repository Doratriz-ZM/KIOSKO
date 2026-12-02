package Service;

import java.time.LocalDate;
import java.util.List;

import model.abstractas.ComprobanteFiscal;
import model.EstadoDGII;

// Esta es una simulacion del envio y respuesta a la dgii
public class EnvioDGIIService {

	private final FacturacionService facturacion;

	public EnvioDGIIService(FacturacionService facturacion) {
		this.facturacion = facturacion;
	}

	// marca el comprobante como enviado y luego procesando
	public void enviar(ComprobanteFiscal comprobante) {
		if (comprobante == null) {
			throw new IllegalArgumentException("No hay comprobante que enviar");
		}
		comprobante.setFechaEnvio(LocalDate.now());
		comprobante.setEstado(EstadoDGII.PROCESANDO);
		facturacion.guardarEstado(comprobante);
	}

	// si no hay errores sera aceptado, pero si hay errores sera rechazado
	public EstadoDGII resolver(ComprobanteFiscal comprobante) {
		if (comprobante == null) {
			throw new IllegalArgumentException("No hay comprobante que resolver");
		}
		List<String> errores = facturacion.obtenerErroresDGII(comprobante);
		EstadoDGII estado = errores.isEmpty() ? EstadoDGII.ACEPTADO : EstadoDGII.RECHAZADO;
		comprobante.setEstado(estado);
		facturacion.guardarEstado(comprobante);
		return estado;
	}
}
