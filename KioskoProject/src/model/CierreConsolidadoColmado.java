package model;

import java.util.ArrayList;

public class CierreConsolidadoColmado {

	private ArrayList<FacturaElectronica> facturas;

	public CierreConsolidadoColmado() {
		facturas = new ArrayList<>();
	}

	public void agregarFactura(FacturaElectronica factura) {
		facturas.add(factura);
	}

	public double calcularVentasTotales() {

		double total = 0;

		for (FacturaElectronica factura : facturas) {
			total += factura.calcularTotal();
		}

		return total;
	}

	public int cantidadFacturas() {
		return facturas.size();
	}

	public void mostrarResumen() {

		System.out.println("===== CIERRE DEL DÍA =====");
		System.out.println("Facturas: " + cantidadFacturas());
		System.out.println("Ventas Totales: RD$ " + calcularVentasTotales());
	}
}
