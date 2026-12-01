package cliente;

public class Cliente extends Persona{
	
	public String tipoComprobante;
	public String Direccion;
	private String telefono;
	

	public Cliente(int Id, String Nombre, String RNC, String tipoComprobante, String Direccion, String telefono) {
		super(Id, Nombre, RNC);
		this.tipoComprobante=tipoComprobante;
		this.Direccion=Direccion;
		this.telefono=telefono;
		// TODO Auto-generated constructor stub
	}
	
	public String gettipoComprobante() {return tipoComprobante;	} 
	public void settipoComprobante(String tipoComprobante) {
			this.tipoComprobante=tipoComprobante;}
		
	public String getDireccion() {return Direccion;}
	public void setDireccion(String Direccion) {
		this.Direccion=Direccion;
	}
	
	public String gettelefono() {return telefono;}
	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}
	
}
