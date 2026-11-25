package com.colmado.facturacion.model;

import java.util.ArrayList;
import com.colmado.facturacion.model.Venta;
import com.colmado.facturacion.repository.AlmacenDatos;


public class ventaService {
	
	private ArrayList<Venta> ventas;
	
	
	public VentaService() {
		this.ventas = AlmacenDatos.getVentas();
	}
	
	//Registrar una venta
	
	public void registrarVenta(Venta venta) {
		
		if (venta == null) {
			System.out.println("La venta no puede estar vacia.");
			return;
		}
		
		ventas.add(venta);
		
		System.out.println("Venta registrada correctamente.");
	}
	
	//Consultar historial de ventas
	
	 public ArrayList<Venta> consultarHistorial() {
	        return new ArrayList<>(ventas);
	    }
	 
	 //Buscar venta por numero
	 
	 public Venta buscarVenta(int numeroVenta) {
		 
		 for(Venta venta : ventas) {
			 
			 if (venta.getNumeroVenta() == numeroVenta) {
				 return venta;
			 }
		 }
		 
		 return null;
	 }
	
}
