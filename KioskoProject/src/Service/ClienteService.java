package Service;

import cliente.Cliente;
import java.util.*;

public class ClienteService {
	final List<Cliente> clientes= new ArrayList<>();
	
	public Cliente registrarCliente(int Id, String Nombre, String RNC, String tipoComprobante, 
			String Direccion, String telefono ) {
		Cliente cliente=new Cliente(Id,Nombre,RNC,tipoComprobante,Direccion,telefono);
		clientes.add(cliente);
		return cliente;
	}
	
	public  Cliente buscarRNC(String RNC) {
		if (RNC==null) {
			
			for(Cliente cliente: clientes) {
				
				if(RNC.equalsIgnoreCase(cliente.getRNC())) {
					return cliente;
				}
			}	
		}
		return null;
	}
	
	public List<Cliente> Listarclientes() {
		return new ArrayList<>(clientes);
	}
	
	

}
