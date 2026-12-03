package Service;

import java.sql.SQLException;
import java.util.List;

import model.Empleado;
import model.Rol;
import repository.ConexionBD;
import repository.EmpleadoBD;
import repository.Esquema;


public class EmpleadoService {

    private final EmpleadoBD bd = new EmpleadoBD();

   
    public static Empleado administradorDePruebas() {
        return new Empleado(null, "José Pedro", null, "jpedro", Rol.ADMINISTRADOR, null, null, true);
    }

    public static boolean modoPruebas() {
        return Boolean.parseBoolean(ConexionBD.config().getProperty("modoPruebas", "false").trim());
    }

    public Empleado autenticar(String usuario, String clave) throws SQLException {
        boolean pruebas = modoPruebas();
        String u = usuario == null ? "" : usuario.trim().toLowerCase();
        if (!Esquema.existe("Empleado")) {
            if (pruebas) return administradorDePruebas();
            throw Esquema.faltaScript("Empleado");
        }
        if (u.isEmpty()) {
            if (!pruebas) throw new IllegalArgumentException("Escribe tu usuario.");
            Empleado admin = bd.administradorPrincipal();
            return admin != null ? admin : administradorDePruebas();
        }
        Empleado e = bd.buscarPorUsuario(u);
        if (e == null) throw new IllegalArgumentException("El usuario «" + u + "» no existe.");
        if (!e.isActivo()) throw new IllegalArgumentException("El usuario «" + u + "» está desactivado.");
        if (!pruebas && !bd.claveCorrecta(u, clave)) throw new IllegalArgumentException("La contraseña no es correcta.");
        return e;
    }

    public List<Empleado> listar() throws SQLException { return bd.listar(); }

    public void crear(Empleado e, String clave) throws SQLException {
        validar(e);
        if (e.getUsuario() == null || !e.getUsuario().trim().matches("[a-zA-Z0-9._-]{3,30}"))
            throw new IllegalArgumentException("El usuario debe tener de 3 a 30 letras, números, punto o guion, sin espacios.");
        if (clave == null || clave.length() < 4) throw new IllegalArgumentException("La contraseña temporal debe tener al menos 4 caracteres.");
        if (bd.buscarPorUsuario(e.getUsuario()) != null) throw new IllegalArgumentException("Ya existe el usuario " + e.getUsuario() + ".");
        e.setUsuario(e.getUsuario().trim().toLowerCase());
        bd.insertar(e, clave);
    }

    public void actualizar(Empleado e) throws SQLException {
        validar(e);
        if (e.getId() == null) throw new IllegalStateException("Este usuario no está guardado en la base de datos.");
        Empleado yo = Sesion.empleado();
        if (yo != null && yo.getId() != null && yo.getId().equals(e.getId()) && (!e.isActivo() || e.getRol() != Rol.ADMINISTRADOR) && yo.getRol() == Rol.ADMINISTRADOR)
            throw new IllegalArgumentException("No puedes quitarte el rol de administrador ni desactivarte a ti mismo.");
        bd.actualizar(e);
    }

    public void cambiarClave(Empleado e, String actual, String nueva, String repetida) throws SQLException {
        if (e.getId() == null) throw new IllegalStateException("Ejecuta kiosko_usuarios.sql para poder guardar contraseñas.");
        if (!modoPruebas() && !bd.claveCorrecta(e.getUsuario(), actual)) throw new IllegalArgumentException("La contraseña actual no es correcta.");
        if (nueva == null || nueva.length() < 8 || !nueva.matches(".*[A-Za-z].*") || !nueva.matches(".*\\d.*"))
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos 8 caracteres, con letras y números.");
        if (!nueva.equals(repetida)) throw new IllegalArgumentException("Las contraseñas nuevas no coinciden.");
        bd.cambiarClave(e.getUsuario(), nueva);
    }

    public void restablecerClave(Empleado e, String temporal) throws SQLException {
        if (temporal == null || temporal.length() < 4) throw new IllegalArgumentException("La contraseña temporal debe tener al menos 4 caracteres.");
        bd.cambiarClave(e.getUsuario(), temporal);
    }

    private static void validar(Empleado e) {
        if (e.getNombre() == null || e.getNombre().isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
        if (e.getRncCedula() != null && !e.getRncCedula().isBlank() && !e.getRncCedula().matches("\\d{11}"))
            throw new IllegalArgumentException("La cédula debe tener 11 dígitos.");
        if (e.getCorreo() != null && !e.getCorreo().isBlank() && !e.getCorreo().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new IllegalArgumentException("El correo no tiene un formato válido.");
    }
}
