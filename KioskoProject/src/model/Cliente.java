package model;

import abstractas.Persona;

public class Cliente extends Persona {

	private String rncCedula;
	private String correo;

	public Cliente
           (String nombre, 
			String telefono, 
			String direccion, 
			String rncCedula, 
			String correo) {

		super(nombre, telefono, direccion);
		this.rncCedula = rncCedula;
		this.correo = correo;
	}

	public String getRncCedula() {
		return rncCedula;
	}

	public String getCorreo() {
		return correo;
	}

	@Override
	public String mostrarDatos() {

		return "Cliente: " 		+ nombre + 
			   "\nRNC/Cédula: " + rncCedula + 
			   "\nCorreo: " 	+ correo;
	}
}