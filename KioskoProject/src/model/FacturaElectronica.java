package model;

import java.time.LocalDate;
import java.util.ArrayList;

import abstractas.ComprobanteFiscal;
import interfaces.ExportableComprobante;
import interfaces.ValidableDGII;

public class FacturaElectronica extends ComprobanteFiscal implements ValidableDGII, ExportableComprobante {

	private Cliente cliente;
	private ArrayList<DetalleVenta> detalles;

	public FacturaElectronica(String ncf, LocalDate fecha, Cliente cliente) {

		super(ncf, fecha);
		this.cliente = cliente;
		this.detalles = new ArrayList<>();
	}

	public void agregarDetalle(DetalleVenta detalle) {
		detalles.add(detalle);
	}

	@Override
	public double calcularTotal() {

		montoTotal = 0;

		for (DetalleVenta d : detalles) {
			montoTotal += d.getTotal();
		}

		return montoTotal;
	}

	@Override
	public boolean validarRNC(String rnc) {
		return rnc != null && rnc.length() >= 9;
	}

	@Override
	public boolean validarNCF(String ncf) {
		return ncf != null && !ncf.isEmpty();
	}

	@Override
	public String exportarJSON() {

		return """
				{
				  "NCF":"%s",
				  "cliente":"%s",
				  "total": %.2f
				}
				""".formatted(numeroNCF, cliente.getNombre(), calcularTotal());
	}

	@Override
	public String exportarTXT() {

		return "NCF: " 			+ numeroNCF + 
			   "\nCliente: " 	+ cliente.getNombre() + 
			   "\nTotal: " 		+ calcularTotal();
	}
}