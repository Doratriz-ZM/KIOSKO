package model;

import model.abstractas.Persona;


public class Empleado extends Persona {

	private String usuario;
	private Rol rol;
	private String correo;
	private boolean activo;

	public Empleado(String id, String nombre, String cedula, String usuario, Rol rol,
			String telefono, String correo, boolean activo) {
		super(id, nombre, cedula, telefono, null);
		this.usuario = usuario;
		this.rol = rol;
		this.correo = correo;
		this.activo = activo;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public Rol getRol() {
		return rol;
	}

	public void setRol(Rol rol) {
		this.rol = rol;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean activo) {
		this.activo = activo;
	}


	public String getIniciales() {
		StringBuilder sb = new StringBuilder();
		for (String p : nombre.trim().split("\\s+")) {
			if (!p.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(p.charAt(0)));
		}
		return sb.toString();
	}

	@Override
	public String mostrarDatos() {
		return "Empleado: " + nombre + "\nUsuario: " + usuario + "\nRol: " + rol.getEtiqueta();
	}
}
