package cliente;

public abstract class Persona {
	protected int Id;
	public String Nombre;
	private String RNC;
	
	public Persona(int Id, String Nombre, String RNC) {
		this.Id=Id;
		this.Nombre=Nombre;
		this.RNC=RNC;
	}
	
	public int getId() {
		return Id;
	} public void setId(int Id) {
		this.Id=Id; }
	
	public String getNombre() {
		return Nombre;
	} public void setNombre(String Nombre) {
		this.Nombre=Nombre; }
	
	public String getRNC() {
		return RNC;
	}public void setIdentificacion(String RNC) {
		this.RNC=RNC; }
	
	
	
}
