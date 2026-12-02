package Service;

import model.Caja;
import model.Empleado;
import model.Rol;
import model.Turno;

public final class Sesion {

    private static Empleado empleado;
    private static Caja caja;
    private static Turno turno;

    private Sesion() {}

    static void iniciar(Empleado e, Caja c, Turno t) { empleado = e; caja = c; turno = t; }
    static void cambiar(Caja c, Turno t) { caja = c; turno = t; }
    public static void cerrar() { empleado = null; caja = null; turno = null; }

    public static Empleado empleado() { return empleado; }
    public static Caja caja() { return caja; }
    public static Turno turno() { return turno; }
    public static boolean activa() { return empleado != null; }

    public static Rol rol() { return empleado == null ? Rol.CAJERO : empleado.getRol(); }
    public static String nombre() { return empleado == null ? "Sin sesión" : empleado.getNombre(); }
    public static String nombreCaja() { return caja == null ? "Sin caja" : caja.getNombreCorto(); }
}
