package model.abstractas;

// datos comunes de clientes y empleados (tabla Persona)
// une la Persona de abstractas (nombre, telefono, direccion) con la del paquete cliente (id, RNC)
public abstract class Persona {

	// persona_id en la base de datos (null mientras no se guarde)
	protected String id;
	protected String nombre;
	// RNC (9 digitos) o cedula (11 digitos)
	protected String rncCedula;
	protected String telefono;
	protected String direccion;

	public Persona(String nombre, String telefono, String direccion) {
		this(null, nombre, null, telefono, direccion);
	}

	public Persona(String id, String nombre, String rncCedula, String telefono, String direccion) {
		this.id = id;
		this.nombre = nombre;
		this.rncCedula = rncCedula;
		this.telefono = telefono;
		this.direccion = direccion;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getRncCedula() {
		return rncCedula;
	}

	public void setRncCedula(String rncCedula) {
		this.rncCedula = rncCedula;
	}

	// nombre que usan FacturacionService y ClienteService
	public String getRNC() {
		return rncCedula;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public abstract String mostrarDatos();
}
