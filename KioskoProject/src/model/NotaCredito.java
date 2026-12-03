package model;

import model.abstractas.ComprobanteFiscal;

import java.time.LocalDate;

// nota de credito tipo 34 que anula una factura completa
public class NotaCredito extends ComprobanteFiscal {

	// factura que se esta anulando
	private FacturaElectronica facturaOrigen;
	// razon de la anulacion
	private String motivo;

	public NotaCredito(String encf, LocalDate fecha, FacturaElectronica facturaOrigen, String motivo) {
		super(encf, fecha);
		this.facturaOrigen = facturaOrigen;
		this.motivo = motivo;
	}

	public FacturaElectronica getFacturaOrigen() {
		return facturaOrigen;
	}

	public String getMotivo() {
		return motivo;
	}

	// la nota copia los montos de la factura original
	@Override
	public void calcularTotales() {
		facturaOrigen.calcularTotales();
		subtotal = facturaOrigen.getSubtotal();
		itbis = facturaOrigen.getItbis();
		total = facturaOrigen.getTotal();
	}

	// en la lista el monto se muestra negativo
	@Override
	public double getMontoConSigno() {
		return getTotal() == 0 ? 0 : -getTotal();
	}

	// necesita factura de origen y motivo
	@Override
	public boolean validarDGII() {
		return super.validarDGII() && facturaOrigen != null
				&& motivo != null && !motivo.isBlank();
	}

	// XML
	@Override
	public String exportarXML() {
		return """
				<NotaCredito>
				  <eNCF>%s</eNCF>
				  <eNCFOrigen>%s</eNCFOrigen>
				  <Motivo>%s</Motivo>
				  <FechaEmision>%s</FechaEmision>
				  <Total>%.2f</Total>
				</NotaCredito>
				""".formatted(encf, facturaOrigen.getEncf(), motivo, fechaEmision, total);
	}
}