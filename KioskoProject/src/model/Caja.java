package model;


public class Caja {

	private final int id;
	private String nombre;
	private boolean activa;

	public Caja(int id, String nombre, boolean activa) {
		this.id = id;
		this.nombre = nombre;
		this.activa = activa;
	}

	public int getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public boolean isActiva() {
		return activa;
	}


	public String getNombreCorto() {
		int i = nombre.indexOf('·');
		return i > 0 ? nombre.substring(0, i).trim() : nombre;
	}

	@Override
	public String toString() {
		return nombre;
	}
}
