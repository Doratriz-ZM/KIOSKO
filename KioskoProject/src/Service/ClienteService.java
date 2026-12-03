package Service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Cliente;
import repository.AlmacenDatos;
import repository.ClienteBD;

// registro y consulta de clientes en la base de datos (antes trabajaba con una lista en memoria)
public class ClienteService {

	private final ClienteBD bd = new ClienteBD();
	private final AlmacenDatos lectura = new AlmacenDatos();

	public Cliente registrarCliente(Cliente cliente) throws SQLException {
		validar(cliente);
		if (bd.idPorRnc(cliente.getRNC()) != null) {
			throw new IllegalArgumentException("Ya existe un cliente con el RNC/cédula " + cliente.getRNC() + ".");
		}
		bd.insertar(cliente);
		return cliente;
	}

	public Cliente actualizarCliente(Cliente cliente) throws SQLException {
		validar(cliente);
		String otro = bd.idPorRnc(cliente.getRNC());
		if (otro != null && !otro.equals(cliente.getId())) {
			throw new IllegalArgumentException("El RNC/cédula " + cliente.getRNC() + " ya pertenece a otro cliente.");
		}
		bd.actualizar(cliente);
		return cliente;
	}

	public Cliente buscarRNC(String RNC) throws SQLException {
		if (RNC == null) {
			return null;
		}
		AlmacenDatos.ClienteRegistro r = lectura.buscarCliente(RNC.replaceAll("[^0-9]", ""));
		return r == null ? null : r.cliente();
	}

	public List<Cliente> Listarclientes() throws SQLException {
		List<Cliente> l = new ArrayList<>();
		for (AlmacenDatos.ClienteRegistro r : lectura.listarClientes()) {
			l.add(r.cliente());
		}
		return l;
	}

	private static void validar(Cliente c) {
		if (c.getNombre() == null || c.getNombre().isBlank()) {
			throw new IllegalArgumentException("El nombre o razón social es obligatorio.");
		}
		String rnc = c.getRNC();
		if (rnc == null || !rnc.matches("\\d{9}|\\d{11}")) {
			throw new IllegalArgumentException("El RNC debe tener 9 dígitos y la cédula 11.");
		}
		if (!"31".equals(c.getTipoComprobante()) && !"32".equals(c.getTipoComprobante())) {
			throw new IllegalArgumentException("El tipo de comprobante debe ser 31 o 32.");
		}
		if (c.getCorreo() != null && !c.getCorreo().isBlank() && !c.getCorreo().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
			throw new IllegalArgumentException("El correo no tiene un formato válido.");
		}
	}
}
