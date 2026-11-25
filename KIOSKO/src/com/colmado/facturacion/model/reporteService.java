package com.colmado.facturacion.model;

import java.util.ArrayList;
import java.time.LocalDate;

import com.colmado.facturacion.model.Venta;
import com.colmado.facturacion.repository.AlmacenDatos;

public class reporteService {
	
	private ArrayList<Venta> ventas;
	
	
	public reporteService() {
		this.ventas = AlmacenDatos.getVentas();
	}
	
	//Reporte de ventas de un dia
	
	public double generarReporteVentas(LocalDate fecha) {
		
		double total = 0;
		
		for (Venta venta : ventas) {
			
			if (venta.getFecha().equals(fecha)) {
				total += venta.getTotal;
			}
		}
		return total;
	}
	
	// Reporte de ventas entre dos fechas
	
	public double generarReporteVentas(
			LocalDate fechaInicio, LocalDate fechaFin) {
		
		double total = 0;
		
		for (Venta venta : ventas) {
			
			if (!venta.getFecha().isBefore(fechaInicio)
					&& !venta.getFecha().isAfter(fechaFin)) {
				
				total += venta.getTotal();
			}
		}
		
		return total;
	}
	
	//Reporte de ventas mensuales
	
	public double generarReporteMnesual(int mes, int anio) {
		
		double total = 0;
		
		for (Venta venta : ventas) {
			
			if (venta.getFecha().getMonthValue() == mes
					&& venta.getFecha().getYear() == anio) {
				
				total += venta.getTotal();
			}
		}
		
		return total;
	}
	
	// Cantidad de ventas registradas
	
	public int contarVentas() {
		return ventas.size();
	}

}
