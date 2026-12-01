package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import model.Cliente;
import model.CierreConsolidadoColmado;
import model.ComprobanteFiscal;
import model.DetalleVenta;
import model.EstadoDGII;
import model.FacturaElectronica;
import model.NotaCredito;
import repository.RepositorioComprobantes;
import util.GeneradorNCF;

// servicio principal de facturacion
// crea facturas notas de credito validaciones y listados
public class FacturacionService {

	// filtro de tipo
	public static final String TIPO_TODOS = "TODOS";
	public static final String TIPO_CIERRE = "CIERRE";

	// almacen ade comprobantes
	private final RepositorioComprobantes almacen;

	// genera los numeros ENCF
	private final GeneradorNCF generador;

	public FacturacionService(RepositorioComprobantes almacen, GeneradorNCF generador) {
		this.almacen = almacen;
		this.generador = generador;
	}

	// Crea una factura tipo 31
	public FacturaElectronica emitirFactura(Cliente cliente, List<DetalleVenta> lineas) {
		if (cliente == null) {
			throw new IllegalArgumentException("El cliente es obligatorio");
		}
		if (lineas == null || lineas.isEmpty()) {
			throw new IllegalArgumentException("La factura debe tener al menos un producto");
		}
		String encf = generador.generarEncf("31");
		FacturaElectronica factura = new FacturaElectronica(encf, LocalDate.now(), cliente);
		for (DetalleVenta linea : lineas) {
			factura.agregarDetalle(linea);
		}
		factura.calcularTotales();
		almacen.guardarComprobante(factura);
		return factura;
	}

	// anula una factura creando una nota de credito tipo 34
	// la factura debe estar aceptada no anulada antes y la nota necesita motivo
	public NotaCredito emitirNotaCredito(FacturaElectronica factura, String motivo) {
		if (factura == null) {
			throw new IllegalArgumentException("Debe indicar la factura a anular");
		}
		if (motivo == null || motivo.isBlank()) {
			throw new IllegalArgumentException("La nota de credito necesita un motivo");
		}
		if (factura.getEstado() != EstadoDGII.ACEPTADO) {
			throw new IllegalStateException("Solo se puede anular una factura aceptada por la DGII. "
					+ "Estado actual de " + factura.getEncf() + ": " + factura.getEstadoDGII());
		}
		if (estaAnulada(factura)) {
			throw new IllegalStateException("La factura " + factura.getEncf() + " ya fue anulada");
		}
		String encf = generador.generarEncf("34");
		NotaCredito nota = new NotaCredito(encf, LocalDate.now(), factura, motivo);
		nota.calcularTotales();
		almacen.guardarComprobante(nota);
		return nota;
	}

	// crea el cierre del dia con las facturas dadas
	// el cierre usa e-NCF tipo 32 y se guarda en el almacen
	public CierreConsolidadoColmado emitirCierre(LocalDate fecha, List<FacturaElectronica> facturas) {
		if (fecha == null) {
			throw new IllegalArgumentException("Debe indicar la fecha del cierre");
		}
		CierreConsolidadoColmado cierre = new CierreConsolidadoColmado(generador.generarEncf("32"), fecha);
		if (facturas != null) {
			for (FacturaElectronica f : facturas) {
				cierre.agregarFactura(f);
			}
		}
		cierre.calcularTotales();
		almacen.guardarComprobante(cierre);
		return cierre;
	}

	// revisa si la factura ya tiene una nota de credito que no fue rechazada
	private boolean estaAnulada(FacturaElectronica factura) {
		for (ComprobanteFiscal c : almacen.listarComprobantes()) {
			if (c instanceof NotaCredito nota
					&& nota.getEstado() != EstadoDGII.RECHAZADO
					&& nota.getFacturaOrigen() != null
					&& factura.getEncf().equals(nota.getFacturaOrigen().getEncf())) {
				return true;
			}
		}
		return false;
	}

	// persiste el estado actual del comprobante (lo usa el envio a la DGII)
	public void guardarEstado(ComprobanteFiscal c) {
		almacen.actualizarEstado(c);
	}

	// dice si el comprobante es valido sin explicar por que
	public boolean validarConDGII(ComprobanteFiscal comprobante) {
		return obtenerErroresDGII(comprobante).isEmpty();
	}

	// devuelve la lista de errores en texto, si la lista esta vacia el comprobante es valido
	public List<String> obtenerErroresDGII(ComprobanteFiscal comprobante) {
		List<String> errores = new ArrayList<>();
		if (comprobante == null) {
			errores.add("No hay comprobante que validar");
			return errores;
		}
		String encf = comprobante.getEncf();
		if (encf == null || !encf.matches("E(31|32|34)\\d{10}")) {
			errores.add("El e-NCF debe ser E + tipo (31, 32 o 34) + 10 digitos. Recibido: " + encf);
		}
		if (comprobante instanceof FacturaElectronica factura) {
			Cliente cliente = factura.getCliente();
			if (cliente == null) {
				errores.add("La factura no tiene cliente");
			} else {
				String rnc = cliente.getRNC();
				// el consumidor final puede no tener RNC o cedula
				if (rnc != null && !rnc.isBlank() && !generador.validarRnc(rnc)) {
					errores.add("El RNC o cedula debe tener 9 u 11 digitos. Recibido: " + rnc);
				}
			}
			if (factura.getDetalles().isEmpty()) {
				errores.add("La factura no tiene productos");
			}
		} else if (comprobante instanceof NotaCredito nota) {
			if (nota.getFacturaOrigen() == null) {
				errores.add("La nota de credito no tiene factura de origen");
			}
			if (nota.getMotivo() == null || nota.getMotivo().isBlank()) {
				errores.add("La nota de credito necesita un motivo");
			}
		}
		return errores;
	}

	// lista los comprobantes para la pantalla de comprobantes
	// tipo puede ser TODOS 31 32 34 o CIERRE
	// estado y fecha si son null no se filtran
	// texto busca en e-NCF nombre y RNC

	public List<ComprobanteFiscal> listarComprobantes(String tipo, EstadoDGII estado,
			LocalDate fecha, String texto) {
		String busqueda = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
		List<ComprobanteFiscal> resultado = new ArrayList<>();
		for (ComprobanteFiscal c : almacen.listarComprobantes()) {
			// cada filtro saca el comprobante si no coincide
			if (tipo != null && !TIPO_TODOS.equals(tipo) && !tipo.equals(tipoDe(c))) {
				continue;
			}
			if (estado != null && c.getEstado() != estado) {
				continue;
			}
			if (fecha != null && !fecha.equals(c.getFechaEmision())) {
				continue;
			}
			if (!busqueda.isEmpty() && !coincideConTexto(c, busqueda)) {
				continue;
			}
			resultado.add(c);
		}
		// los mas recientes primero
		resultado.sort(Comparator.comparing(ComprobanteFiscal::getFechaEmision).reversed());
		return resultado;
	}

	// saca el tipo del comprobante desde el e-NCF
	private String tipoDe(ComprobanteFiscal c) {
		if (c instanceof CierreConsolidadoColmado) {
			return TIPO_CIERRE;
		}
		String encf = c.getEncf();
		// evita error si el e-NCF es muy corto
		if (encf == null || encf.length() < 3) {
			return "";
		}
		return encf.substring(1, 3);
	}

	// revisa si el texto aparece en el e-NCF o en los datos del cliente
	private boolean coincideConTexto(ComprobanteFiscal c, String busqueda) {
		if (c.getEncf() != null && c.getEncf().toLowerCase(Locale.ROOT).contains(busqueda)) {
			return true;
		}
		Cliente cliente = clienteDe(c);
		if (cliente == null) {
			return false;
		}
		return contiene(cliente.getNombre(), busqueda) || contiene(cliente.getRNC(), busqueda);
	}

	// factura usa su cliente y la nota usa el cliente de la factura original
	private Cliente clienteDe(ComprobanteFiscal c) {
		if (c instanceof FacturaElectronica f) {
			return f.getCliente();
		}
		if (c instanceof NotaCredito n && n.getFacturaOrigen() != null) {
			return n.getFacturaOrigen().getCliente();
		}
		return null;
	}

	// busca un texto sin importar mayusculas
	private boolean contiene(String valor, String busqueda) {
		return valor != null && valor.toLowerCase(Locale.ROOT).contains(busqueda);
	}

	// CALCULOS

	// subtotal de una sola linea
	public double calcularSubtotal(DetalleVenta linea) {
		return linea.calcularSubtotal();
	}

	// subtotal de varias lineas
	public double calcularSubtotal(List<DetalleVenta> lineas) {
		double sum = 0;
		for (DetalleVenta l : lineas) {
			sum += l.calcularSubtotal();
		}
		return sum;
	}

	// ITBIS de una base dada
	public double calcularItbis(double base) {
		return generador.calcularItbis(base);
	}

	// ITBIS de varias lineas
	public double calcularItbis(List<DetalleVenta> lineas) {
		double sum = 0;
		for (DetalleVenta l : lineas) {
			sum += l.calcularITBIS();
		}
		return sum;
	}

	// total a partir de subtotal e ITBIS
	public double calcularTotal(double subtotal, double itbis) {
		return subtotal + itbis;
	}

	// total de varias lineas
	public double calcularTotal(List<DetalleVenta> lineas) {
		return calcularSubtotal(lineas) + calcularItbis(lineas);
	}
}
