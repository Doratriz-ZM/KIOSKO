package Service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Caja;
import model.Empleado;
import model.Turno;
import repository.AlmacenDatos;
import repository.CajaBD;
import repository.Esquema;


public class CajaService {

    private final CajaBD bd = new CajaBD();

	  private static final Caja CAJA_SIN_TABLA = new Caja(0, "Caja 1 · Mostrador", true);

    public record EstadoCaja(Caja caja, Turno turno) {
        public boolean libre() { return turno == null; }
    }

    public boolean disponible() { return Esquema.existe("Turno"); }

    public List<Caja> listarCajas() throws SQLException {
        if (!disponible()) return List.of(CAJA_SIN_TABLA);
        List<Caja> l = bd.listarCajas();
        return l.isEmpty() ? List.of(bd.agregarCaja("Caja 1 · Mostrador")) : l;
    }

    public List<EstadoCaja> estadoCajas() throws SQLException {
        List<EstadoCaja> l = new ArrayList<>();
        for (Caja c : listarCajas()) l.add(new EstadoCaja(c, disponible() ? bd.turnoAbierto(c) : null));
        return l;
    }

   
    public void entrar(Empleado e, Caja c) throws SQLException {
        Sesion.iniciar(e, c, turnoPara(e, c));
    }

    public Turno cambiarCaja(Caja c) throws SQLException {
        if (!Sesion.activa()) throw new IllegalStateException("No hay una sesión iniciada.");
        if (Sesion.caja() != null && Sesion.caja().getId() == c.getId()) throw new IllegalArgumentException("Ya estás en " + c.getNombreCorto() + ".");
        Turno t = turnoPara(Sesion.empleado(), c);
        Sesion.cambiar(c, t);
        return t;
    }

    private Turno turnoPara(Empleado e, Caja c) throws SQLException {
        if (!disponible() || e.getId() == null || c.getId() == 0) return null;
        return bd.turnoAbierto(c);
    }

    public boolean puedeAbrirTurno() {
        return Sesion.activa() && Sesion.turno() == null && disponible()
            && Sesion.empleado().getId() != null && Sesion.caja() != null && Sesion.caja().getId() != 0;
    }

    public record ResumenTurno(int facturas, double subtotal, double itbis, int notas, double totalNotas, boolean exacto) {
        public double neto() { return Math.round((subtotal + itbis - totalNotas) * 100) / 100.0; }
    }

    public ResumenTurno resumenTurno(Turno t) throws SQLException {
        if (t != null && bd.registraComprobantes()) {
            double[] r = bd.resumenTurno(t.getId());
            return new ResumenTurno((int) r[0], r[1], r[2], (int) r[3], r[4], true);
        }
        LocalDate desde = t == null ? LocalDate.now() : t.getApertura().toLocalDate();
        AlmacenDatos.Resumen r = new AlmacenDatos().resumen(desde, LocalDate.now().plusDays(1));
        return new ResumenTurno(r.facturas(), r.subtotal(), r.itbis(), r.notas(), r.totalNotas(), false);
    }

    public void registrar(model.abstractas.ComprobanteFiscal c) {
        Turno t = Sesion.turno();
        if (t == null || c == null || c.getId() == null || !bd.registraComprobantes()) return;
        try {
            bd.vincular(t.getId(), c.getId());
        } catch (SQLException e) {
            System.err.println("No se pudo asociar el comprobante " + c.getEncf() + " al turno: " + e.getMessage());
        }
    }

 
    public Turno abrirTurno(double fondoInicial) throws SQLException {
        if (!Sesion.activa()) throw new IllegalStateException("No hay una sesión iniciada.");
        if (!disponible()) throw new IllegalStateException("Ejecuta kiosko_usuarios.sql para registrar turnos.");
        if (Sesion.empleado().getId() == null) throw new IllegalStateException("El usuario de pruebas no puede abrir turnos; entra con un usuario de la base.");
        if (fondoInicial < 0) throw new IllegalArgumentException("El fondo inicial no puede ser negativo.");
        Turno t = bd.turnoAbierto(Sesion.caja());
        if (t == null) t = bd.abrirTurno(Sesion.caja(), Sesion.empleado(), fondoInicial);
        Sesion.cambiar(Sesion.caja(), t);
        return t;
    }

  
    public double ventasDelTurno(Turno t) throws SQLException {
        return resumenTurno(t).neto();
    }

    public Turno cerrarTurno(double efectivoContado, String observaciones) throws SQLException {
        Turno t = Sesion.turno();
        if (t == null) throw new IllegalStateException(disponible()
            ? "No hay un turno abierto en esta caja."
            : "Ejecuta kiosko_usuarios.sql para registrar turnos y cuadres de caja.");
        if (efectivoContado < 0) throw new IllegalArgumentException("El efectivo contado no puede ser negativo.");
        t.cerrar(ventasDelTurno(t), efectivoContado, observaciones);
        bd.cerrarTurno(t);
        Sesion.cambiar(Sesion.caja(), null);
        return t;
    }
}
