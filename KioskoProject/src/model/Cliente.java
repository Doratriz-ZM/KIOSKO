package model;

import model.abstractas.Persona;


public class Cliente extends Persona {

	
	private String tipoComprobante;
	private String correo;

	public Cliente
           (String nombre, 
			String telefono, 
			String direccion, 
			String rncCedula, 
			String correo) {

		super(null, nombre, rncCedula, telefono, direccion);
		this.correo = correo;
		this.tipoComprobante = rncCedula != null && rncCedula.length() == 9 ? "31" : "32";
	}


	public Cliente(String id, String nombre, String rncCedula, String tipoComprobante,
			String direccion, String telefono, String correo) {
		super(id, nombre, rncCedula, telefono, direccion);
		this.tipoComprobante = tipoComprobante;
		this.correo = correo;
	}

	public String getTipoComprobante() {
		return tipoComprobante;
	}

	public void setTipoComprobante(String tipoComprobante) {
		this.tipoComprobante = tipoComprobante;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public boolean esConsumidorFinal() {
		return rncCedula == null || rncCedula.isBlank();
	}

	@Override
	public String mostrarDatos() {

		return "Cliente: " 		+ nombre + 
			   "\nRNC/Cédula: " + rncCedula + 
			   "\nCorreo: " 	+ correo;
	}
}
