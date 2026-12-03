package Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import model.Cliente;
import model.CierreConsolidadoColmado;
import model.abstractas.ComprobanteFiscal;
import model.DetalleVenta;
import model.EstadoDGII;
import model.FacturaElectronica;
import model.NotaCredito;
import repository.RepositorioComprobantes;
import util.GeneradorNCF;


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


	public FacturaElectronica emitirFactura(Cliente cliente, List<DetalleVenta> lineas) {
		return emitirFactura(cliente, lineas, "31");
	}

	
	public FacturaElectronica emitirFactura(Cliente cliente, List<DetalleVenta> lineas, String tipoEcf) {
		if (cliente == null) {
			throw new IllegalArgumentException("El cliente es obligatorio");
		}
		if (lineas == null || lineas.isEmpty()) {
			throw new IllegalArgumentException("La factura debe tener al menos un producto");
		}
		if ("31".equals(tipoEcf) && (cliente.getRNC() == null || cliente.getRNC().isBlank())) {
			throw new IllegalArgumentException("La factura de credito fiscal (31) requiere el RNC del cliente");
		}
		String encf = generador.generarEncf(tipoEcf);
		FacturaElectronica factura = new FacturaElectronica(encf, LocalDate.now(), cliente, tipoEcf);
		for (DetalleVenta linea : lineas) {
			factura.agregarDetalle(linea);
		}
		factura.calcularTotales();
		almacen.guardarComprobante(factura);
		return factura;
	}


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

	public void guardarEstado(ComprobanteFiscal c) {
		almacen.actualizarEstado(c);
	}

	public boolean validarConDGII(ComprobanteFiscal comprobante) {
		return obtenerErroresDGII(comprobante).isEmpty();
	}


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


	public List<ComprobanteFiscal> listarComprobantes(String tipo, EstadoDGII estado,
			LocalDate fecha, String texto) {
		String busqueda = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
		List<ComprobanteFiscal> resultado = new ArrayList<>();
		for (ComprobanteFiscal c : almacen.listarComprobantes()) {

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
	
		resultado.sort(Comparator.comparing(ComprobanteFiscal::getFechaEmision).reversed());
		return resultado;
	}


	private String tipoDe(ComprobanteFiscal c) {
		if (c instanceof CierreConsolidadoColmado) {
			return TIPO_CIERRE;
		}
		String encf = c.getEncf();
	
		if (encf == null || encf.length() < 3) {
			return "";
		}
		return encf.substring(1, 3);
	}

	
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


	private Cliente clienteDe(ComprobanteFiscal c) {
		if (c instanceof FacturaElectronica f) {
			return f.getCliente();
		}
		if (c instanceof NotaCredito n && n.getFacturaOrigen() != null) {
			return n.getFacturaOrigen().getCliente();
		}
		return null;
	}

	
	private boolean contiene(String valor, String busqueda) {
		return valor != null && valor.toLowerCase(Locale.ROOT).contains(busqueda);
	}


	
	
	
	public double calcularSubtotal(DetalleVenta linea) {
		return linea.calcularSubtotal();
	}


	public double calcularSubtotal(List<DetalleVenta> lineas) {
		double sum = 0;
		for (DetalleVenta l : lineas) {
			sum += l.calcularSubtotal();
		}
		return sum;
	}


	public double calcularItbis(double base) {
		return generador.calcularItbis(base);
	}


	public double calcularItbis(List<DetalleVenta> lineas) {
		double sum = 0;
		for (DetalleVenta l : lineas) {
			sum += l.calcularITBIS();
		}
		return sum;
	}


	public double calcularTotal(double subtotal, double itbis) {
		return subtotal + itbis;
	}


	public double calcularTotal(List<DetalleVenta> lineas) {
		return calcularSubtotal(lineas) + calcularItbis(lineas);
	}
}
