package vista.dialogos;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.componentes.*;
import java.time.LocalDate;
import repository.AlmacenDatos;
import repository.AlmacenDatos.Resumen;
import vista.marco.Navegador;
import vista.tema.*;
import Service.Sesion;
import model.Empleado;
import model.Turno;


public class MenuCuenta extends Tarjeta {

    public MenuCuenta() {
        super(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[320!]"), 12, 18, 0.30f, 10);
        recortar();
        Empleado yo = Sesion.empleado();
        Turno turno = Sesion.turno();
        JPanel u = Ui.transparente(new MigLayout("insets 20 20 12 20, gap 0", "[]12[grow]", "[][]"));
        u.add(Graficos.avatar(yo == null ? "?" : yo.getIniciales(), 48, Paleta.AZUL_ACERO), "spany 2");
        u.add(Ui.texto(Sesion.nombre(), Tipografia.semibold(16f), Paleta.CARBON), "wrap");
        u.add(Ui.texto(yo == null ? "" : yo.getUsuario() + " · " + yo.getRol().getEtiqueta(), Tipografia.regular(13f), Paleta.TEXTO_SUAVE));
        add(u, "growx");

        Bloque bt = new Bloque(new MigLayout("insets 12 14 12 14, gap 0, fillx", "[]8[grow]", "[][]10[]6[]"), Paleta.GRIS_CLARO, 10);
        bt.add(new JLabel(Iconos.de("efectivo", 18, turno != null ? Paleta.VERDE : Paleta.TEXTO_SUAVE)), "spany 2, aligny top");
        bt.add(Ui.texto(Sesion.caja() == null ? "Sin caja" : Sesion.caja().getNombre(), Tipografia.semibold(14f), Paleta.CARBON), "wrap");
        bt.add(Ui.texto(turno != null ? "Turno abierto · " + turno.getApertura().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM h:mm a")) + " · " + turno.getEmpleadoNombre()
                : "Sin turno abierto", Tipografia.regular(12f), Paleta.TEXTO_SUAVE), "wrap");
        bt.add(Ui.separador(), "span 2, growx, wrap");
        JPanel cifras = Ui.transparente(new MigLayout("insets 0, gap 0, fillx", "[60%][40%]"));
        Resumen r;
        try { r = new AlmacenDatos().resumenDia(LocalDate.now()); } catch (java.sql.SQLException e) { r = null; }
        cifras.add(Ui.texto("Ventas de hoy", Tipografia.regular(11f), Paleta.TEXTO_SUAVE));
        cifras.add(Ui.texto("Facturas", Tipografia.regular(11f), Paleta.TEXTO_SUAVE), "wrap");
        cifras.add(Ui.texto(r == null ? "Sin conexión" : Formato.rd(r.total()), Tipografia.bold(14f), Paleta.CARBON));
        cifras.add(Ui.texto(r == null ? "—" : String.valueOf(r.facturas()), Tipografia.bold(14f), Paleta.CARBON));
        bt.add(cifras, "span 2, growx");
        add(bt, "growx, gapleft 20, gapright 20, gapbottom 12");

        add(opcion("usuario", "Mi perfil", null, () -> Dialogos.perfil()), "growx, gapleft 8, gapright 8");
        add(opcion("cambiar", "Cambiar de caja", null, () -> Dialogos.cambiarCaja()), "growx, gapleft 8, gapright 8");
        add(opcion("usuarios", "Cambiar de usuario", null, () -> Dialogos.cambiarUsuario()), "growx, gapleft 8, gapright 8");
        if (turno != null) add(opcion("efectivo", "Cerrar turno y cuadrar caja", null, () -> Dialogos.cerrarTurno()), "growx, gapleft 8, gapright 8");
        else add(opcion("efectivo", "Abrir turno", null, () -> Dialogos.abrirTurno()), "growx, gapleft 8, gapright 8");
        add(opcion("teclado", "Atajos de teclado", "F1", () -> Dialogos.atajos()), "growx, gapleft 8, gapright 8");
        add(opcion("ayuda", "Ayuda y soporte", null, () -> Dialogos.ayuda()), "growx, gapleft 8, gapright 8, gapbottom 8");
        add(Ui.separador(), "growx");
        JComponent salir = opcion("salir", "Cerrar sesión", null, Dialogos::confirmarSalir);
        add(salir, "growx, gapleft 8, gapright 8, gaptop 8, gapbottom 8");
        add(Ui.separador(), "growx");
        add(Ui.texto("Kiosko v1.0 · Ambiente de certificación DGII", Tipografia.regular(11f), Paleta.TEXTO_TENUE), "gapleft 20, gaptop 12, gapbottom 14");
    }

    private JComponent opcion(String icono, String texto, String atajo, Runnable accion) {
        boolean peligro = icono.equals("salir");
        JPanel f = new JPanel(new MigLayout("insets 10 12 10 12, gap 12, fillx", "[][grow][]")) {
            boolean hover;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                    @Override public void mouseClicked(MouseEvent e) { Navegador.cerrar(); accion.run(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                if (hover) { Graphics2D g2 = Ui.aa(g); Ui.rellenarRedondeado(g2, peligro ? Paleta.ERR_FONDO : Paleta.GRIS_CLARO, 0, 0, getWidth(), getHeight(), 8); g2.dispose(); }
            }
        };
        f.setOpaque(false);
        f.setCursor(Ui.mano());
        Color c = peligro ? Paleta.ERR_TEXTO : Paleta.AZUL_PETROLEO;
        f.add(new JLabel(Iconos.de(icono, 20, c)));
        f.add(Ui.texto(texto, peligro ? Tipografia.semibold(14f) : Tipografia.regular(14f), peligro ? Paleta.ERR_TEXTO : Paleta.CARBON));
        if (atajo != null) f.add(Insignia.contorno(atajo, Paleta.TEXTO_SUAVE));
        else if (!peligro) f.add(new JLabel(Iconos.de("derecha", 18, new Color(0x9AA8B6))));
        return f;
    }
}
