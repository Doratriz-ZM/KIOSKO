package repository;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

// pide el siguiente e-NCF
public final class SecuenciaNCFBD {

	private SecuenciaNCFBD() {}

	public static String siguiente(String tipo) {
		try (Connection con = ConexionBD.abrir();
			 CallableStatement cs = con.prepareCall("{call usp_GenerarEncf(?, ?)}")) {
			cs.setString(1, tipo);
			cs.registerOutParameter(2, Types.VARCHAR);
			cs.execute();
			return cs.getString(2);
		} catch (SQLException e) {
			throw new IllegalStateException("No se pudo generar el e-NCF: " + e.getMessage(), e);
		}
	}
}
