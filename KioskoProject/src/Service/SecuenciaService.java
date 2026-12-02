package Service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

import repository.SecuenciaBD;


public class SecuenciaService {

    private final SecuenciaBD bd = new SecuenciaBD();

    public Map<String, String> tipos() throws SQLException { return bd.tipos(); }

    public static long numero(String texto, String tipo) {
        String t = texto == null ? "" : texto.trim().toUpperCase();
        if (t.startsWith("E")) {
            if (!t.matches("E\\d{12}")) throw new IllegalArgumentException("El e-NCF debe ser E + tipo + 10 dígitos (ej. E" + tipo + "0000000001).");
            if (!t.substring(1, 3).equals(tipo)) throw new IllegalArgumentException(t + " no es del tipo " + tipo + ".");
            return Long.parseLong(t.substring(3));
        }
        if (!t.matches("\\d{1,10}")) throw new IllegalArgumentException("Escribe el número de la secuencia (hasta 10 dígitos) o el e-NCF completo.");
        return Long.parseLong(t);
    }

    public long agregarRango(String tipo, String desdeTxt, String hastaTxt, LocalDate vence) throws SQLException {
        long desde = numero(desdeTxt, tipo), hasta = numero(hastaTxt, tipo);
        if (desde < 1) throw new IllegalArgumentException("El rango empieza en 1 como mínimo.");
        if (hasta < desde) throw new IllegalArgumentException("«Hasta» debe ser mayor o igual que «Desde».");
        if (vence != null && vence.isBefore(LocalDate.now())) throw new IllegalArgumentException("La fecha de vencimiento ya pasó.");
        bd.guardarRango(tipo, desde, hasta, vence);
        return hasta - desde + 1;
    }
}
