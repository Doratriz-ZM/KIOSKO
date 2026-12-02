package model;

import model.abstractas.ComprobanteFiscal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// cierre del dia que junta todas las facturas de consumo tipo 32
public class CierreConsolidadoColmado extends ComprobanteFiscal {

	// dia del cierre
	private LocalDate fechaCierre;
	// facturas del cierre
	private List<FacturaElectronica> facturas;
	// suma de todas las ventas
	private double totalVentas;

	public CierreConsolidadoColmado(String encf, LocalDate fechaCierre) {
		super(encf, fechaCierre);
		this.fechaCierre = fechaCierre;
		this.facturas = new ArrayList<>();
	}

	public LocalDate getFechaCierre() {
		return fechaCierre;
	}

	// lista de solo lectura
	public List<FacturaElectronica> getFacturas() {
		return Collections.unmodifiableList(facturas);
	}

	public void agregarFactura(FacturaElectronica factura) {
		facturas.add(factura);
	}

	public double getTotalVentas() {
		return totalVentas;
	}

	// suma los montos de todas las facturas
	@Override
	public void calcularTotales() {
		double sub = 0;
		double imp = 0;
		double tot = 0;
		for (FacturaElectronica f : facturas) {
			f.calcularTotales();
			sub += f.getSubtotal();
			imp += f.getItbis();
			tot += f.getTotal();
		}
		subtotal = redondear(sub);
		itbis = redondear(imp);
		totalVentas = redondear(tot);
		total = totalVentas;
	}

	// XML cantidad de facturas y total
	@Override
	public String exportarXML() {
		return """
				<CierreConsolidado>
				  <eNCF>%s</eNCF>
				  <FechaCierre>%s</FechaCierre>
				  <CantidadFacturas>%d</CantidadFacturas>
				  <TotalVentas>%.2f</TotalVentas>
				</CierreConsolidado>
				""".formatted(encf, fechaCierre, facturas.size(), totalVentas);
	}
}