package repository;

import java.util.List;

import model.ComprobanteFiscal;

// contrato que necesita el modulo de facturacion para guardar y leer comprobantes
public interface RepositorioComprobantes {

	// inserta el comprobante y le asigna su id
	void guardarComprobante(ComprobanteFiscal c);

	// actualiza solo el estado en la DGII
	void actualizarEstado(ComprobanteFiscal c);

	// devuelve todos los comprobantes en orden de creacion
	List<ComprobanteFiscal> listarComprobantes();
}
