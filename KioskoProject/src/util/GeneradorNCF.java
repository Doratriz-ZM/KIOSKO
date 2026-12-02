package util;

import java.util.HashMap;
import java.util.Map;

// genera los numeros de comprobante y hace calculos de impuestos
public class GeneradorNCF {

	// tasa general de ITBIS en porcentaje
	private static final double TASA_ITBIS = 18.0;

	// con la base de datos viene de usp_GenerarEncf (SecuenciaNCF)
	@FunctionalInterface
	public interface FuenteEncf {
		String siguiente(String tipo);
	}

	private final FuenteEncf fuente;

	private final Map<String, Integer> secuencia = new HashMap<>();

	public GeneradorNCF() {
		this.fuente = this::siguienteEnMemoria;
	}

	public GeneradorNCF(FuenteEncf fuente) {
		this.fuente = fuente;
	}

	// crea el siguiente eNCF del tipo indicado
	public synchronized String generarEncf(String tipo) {
		if (tipo == null || !tipo.matches("31|32|34")) {
			throw new IllegalArgumentException("Tipo de comprobante no soportado: " + tipo);
		}
		return fuente.siguiente(tipo);
	}

	private String siguienteEnMemoria(String tipo) {
		int siguiente = secuencia.getOrDefault(tipo, 0) + 1;
		secuencia.put(tipo, siguiente);
		return "E" + tipo + String.format("%010d", siguiente);
	}

	// sobrecarga 1 ITBIS con la tasa general
	public double calcularItbis(double base) {
		return calcularItbis(base, TASA_ITBIS);
	}

	// sobrecarga 2 ITBIS con una tasa diferente
	public double calcularItbis(double base, double tasa) {
		return Math.round(base * tasa) / 100.0;
	}

	// RNC tiene 9 digitos y cedula tiene 11
	public boolean validarRnc(String rnc) {
		return rnc != null && rnc.matches("\\d{9}|\\d{11}");
	}
}
