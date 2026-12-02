package model;

import model.abstractas.ComprobanteFiscal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


// factura electronica con cliente y lista de productos
public class FacturaElectronica extends ComprobanteFiscal {

	private Cliente cliente;
	// lineas de la factura
	private List<DetalleVenta> detalles;
	// tipo de comprobante como texto ej 31
	private String tipoEcf;

	public FacturaElectronica(String encf, LocalDate fecha, Cliente cliente, String tipoEcf) {
		super(encf, fecha);
		this.cliente = cliente;
		this.tipoEcf = tipoEcf;
		this.detalles = new ArrayList<>();
	}

	// constructor sobrecargado
	// si no se indica tipo se usa 31 que es credito fiscal
	public FacturaElectronica(String encf, LocalDate fecha, Cliente cliente) {
		this(encf, fecha, cliente, "31");
	}

	public Cliente getCliente() {
		return cliente;
	}

	public String getTipoEcf() {
		return tipoEcf;
	}

	// devuelve la lista sin permitir cambiarla desde afuera
	public List<DetalleVenta> getDetalles() {
		return Collections.unmodifiableList(detalles);
	}

	// agrega una linea y vuelve a calcular los totales
	// si el producto ya esta en la factura suma la cantidad en vez de repetir la linea
	public void agregarDetalle(DetalleVenta detalle) {
		for (DetalleVenta existente : detalles) {
			if (Objects.equals(existente.getProducto().getCodigo(), detalle.getProducto().getCodigo())) {
				existente.setCantidad(existente.getCantidad() + detalle.getCantidad());
				calcularTotales();
				return;
			}
		}
		detalles.add(detalle);
		calcularTotales();
	}

	// suma los subtotales e ITBIS de todas las lineas
	@Override
	public void calcularTotales() {
		double sub = 0;
		double imp = 0;
		for (DetalleVenta d : detalles) {
			sub += d.calcularSubtotal();
			imp += d.calcularITBIS();
		}
		subtotal = redondear(sub);
		itbis = redondear(imp);
		total = redondear(subtotal + itbis);
	}

	// la factura es valida si tiene formato, cliente y productos
	@Override
	public boolean validarDGII() {
		return super.validarDGII() && cliente != null && !detalles.isEmpty();
	}

	// XML
	@Override
	public String exportarXML() {
		StringBuilder sb = new StringBuilder();
		sb.append("<FacturaElectronica>\n");
		sb.append("  <eNCF>").append(encf).append("</eNCF>\n");
		sb.append("  <TipoeCF>").append(tipoEcf).append("</TipoeCF>\n");
		sb.append("  <FechaEmision>").append(fechaEmision).append("</FechaEmision>\n");
		sb.append("  <Cliente>").append(cliente.getNombre()).append("</Cliente>\n");
		sb.append("  <Detalles>\n");
		// una linea por cada producto
		for (DetalleVenta d : detalles) {
			sb.append("    <Item>")
			  .append(d.getProducto().getNombre())
			  .append(" x").append(d.getCantidad())
			  .append("</Item>\n");
		}
		sb.append("  </Detalles>\n");
		sb.append(String.format("  <Subtotal>%.2f</Subtotal>%n", subtotal));
		sb.append(String.format("  <ITBIS>%.2f</ITBIS>%n", itbis));
		sb.append(String.format("  <Total>%.2f</Total>%n", total));
		sb.append("</FacturaElectronica>\n");
		return sb.toString();
	}
}
