package vista.marco;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.componentes.*;
import vista.tema.*;


public final class Navegador {
    private Navegador() {}

    private static VentanaPrincipal ventana;
    private static Superposicion capa;
    private static JLayeredPane capas;

    static void iniciar(VentanaPrincipal v, Superposicion s, JLayeredPane l) { ventana = v; capa = s; capas = l; }

    public static void ir(String pagina) { capa.cerrar(); ventana.mostrarPagina(pagina); }
    public static void cerrarSesion() { capa.cerrar(); ventana.mostrarLogin(); }
    public static void entrar() { ventana.mostrarApp(); }

    public static void recargar() { capa.cerrar(); ventana.recargarActual(); }

    public static void actualizarSesion() { ventana.actualizarEncabezado(); }

    public static void modal(JComponent c) { capa.modal(c, null); }
    public static void lateral(JComponent c) { capa.lateral(c, null); }
    public static void menu(JComponent c, int xDerecha, int yArriba, int flechaX, Runnable alCerrar) { capa.menu(c, xDerecha, yArriba, flechaX, alCerrar); }
    public static void cerrar() { capa.cerrar(); }
    public static JFrame marco() { return ventana; }

    public enum TipoAviso { EXITO, INFO, ERROR }

    public static void aviso(String titulo, String detalle, TipoAviso tipo) {
        Color fondo, color; String icono;
        switch (tipo) {
            case EXITO: fondo = Paleta.OK_FONDO; color = Paleta.OK_TEXTO; icono = "ok"; break;
            case ERROR: fondo = Paleta.ERR_FONDO; color = Paleta.ERR_TEXTO; icono = "error"; break;
            default: fondo = Paleta.PROC_FONDO; color = Paleta.PROC_TEXTO; icono = "info";
        }
        Tarjeta t = Tarjeta.flotante(new MigLayout("insets 14 16 14 16, gap 12", "[][grow]"), 10);
        t.add(Graficos.iconoEnRecuadro(icono, 34, 18, fondo, color, 8), "spany 2, aligny top");
        t.add(Ui.texto(titulo, Tipografia.semibold(14f), Paleta.CARBON), "wrap");
        if (detalle != null) t.add(Ui.texto(detalle, Tipografia.regular(12f), Paleta.TEXTO_SUAVE), "skip 1");
        Dimension d = t.getPreferredSize();
        int w = Math.max(340, d.width);
        t.setBounds(capas.getWidth() - w - 12, 64, w, d.height);
        capas.add(t, JLayeredPane.DRAG_LAYER);
        capas.revalidate(); capas.repaint();
        Timer timer = new Timer(3200, e -> { capas.remove(t); capas.repaint(); });
        timer.setRepeats(false); timer.start();
    }
}
