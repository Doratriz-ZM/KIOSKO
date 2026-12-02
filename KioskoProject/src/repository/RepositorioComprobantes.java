package repository;

import java.util.List;

import model.abstractas.ComprobanteFiscal;


public interface RepositorioComprobantes {


	void guardarComprobante(ComprobanteFiscal c);


	void actualizarEstado(ComprobanteFiscal c);


	List<ComprobanteFiscal> listarComprobantes();
}
