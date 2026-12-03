package vista.marco;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.componentes.*;
import vista.dialogos.MenuCuenta;
import vista.dialogos.MenuNotificaciones;
import vista.tema.*;
import Service.Servicios;
import Service.Sesion;
import model.Empleado;
import model.Turno;


public class Encabezado extends JPanel {

    private final ZonaActiva campana;
    private final ZonaActiva cuenta;
    private final JLabel lblCaja = Ui.texto("", Tipografia.semibold(12f), new Color(0xBFE3CC));
    private final Bloque caja;
    private final JLabel lblNombre = Ui.texto("", Tipografia.semibold(13f), Color.WHITE);
    private final JLabel lblRol = Ui.texto("", Tipografia.regular(12f), new Color(0x9FB3C8));
    private final JPanel avatar = Ui.transparente(new BorderLayout());

   
    private boolean hayAvisos, puntoVisible = true;
    private java.util.Set<String> conocidos;
    private final Timer parpadeo;
    private int pasosParpadeo;
    private final Timer revision;
    private boolean revisando;

    public Encabezado() {
        super(new MigLayout("insets 0 24 0 12, gap 0, fill", "[]push[]16[]8[]", "[64!]"));
        setBackground(Paleta.AZUL_MARINO);

        add(Graficos.logo(30, "Kiosko POS", new Color(0xEEF0F2)));

        caja = new Bloque(new MigLayout("insets 6 10 6 10, gap 6"), new Color(0x1F3A52), 6).borde(new Color(0x2E5270));
        caja.add(new JLabel(Iconos.de("efectivo", 14, new Color(0xBFE3CC))));
        caja.add(lblCaja);
        caja.setCursor(Ui.mano());
        Ui.alClic(caja, vista.dialogos.Dialogos::cambiarCaja);
        add(caja);

        campana = new ZonaActiva(new MigLayout("insets 0, align center center"));
        JComponent iconoCampana = new JComponent() {
            { setPreferredSize(new Dimension(24, 24)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                Iconos.pintar(g2, "campana", 2, 2, 20, Color.WHITE);
                if (hayAvisos && puntoVisible) {
                    g2.setColor(Paleta.AZUL_MARINO); g2.fillOval(13, 0, 11, 11);
                    g2.setColor(Paleta.VERDE); g2.fillOval(15, 2, 7, 7);
                }
                g2.dispose();
            }
        };
        campana.add(iconoCampana);
        campana.setPreferredSize(new Dimension(44, 40));
        campana.setToolTipText("Notificaciones");
        campana.getAccessibleContext().setAccessibleName("Notificaciones");
        campana.alClic(() -> {
            campana.setActiva(true);
            Point p = SwingUtilities.convertPoint(campana, campana.getWidth() / 2, campana.getHeight(), Navegador.marco().getLayeredPane());
            Navegador.menu(new MenuNotificaciones(this::revisarAvisos), p.x + 172, p.y - 4, p.x, () -> { campana.setActiva(false); revisarAvisos(); });
        });
        add(campana);

        cuenta = new ZonaActiva(new MigLayout("insets 4 8 4 8, gap 10", "[][]14[]"));
        cuenta.add(avatar);
        JPanel nombre = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        nombre.add(lblNombre);
        nombre.add(lblRol);
        cuenta.add(nombre);
        cuenta.add(new JLabel(Iconos.de("menu", 20, Color.WHITE)));
        cuenta.getAccessibleContext().setAccessibleName("Menú de la cuenta");
        cuenta.alClic(() -> {
            cuenta.setActiva(true);
            Point p = SwingUtilities.convertPoint(cuenta, cuenta.getWidth(), cuenta.getHeight(), Navegador.marco().getLayeredPane());
            Navegador.menu(new MenuCuenta(), p.x + 8, p.y - 4, p.x - 24, () -> cuenta.setActiva(false));
        });
        add(cuenta);

        parpadeo = new Timer(450, e -> {
            puntoVisible = !puntoVisible;
            if (--pasosParpadeo <= 0) { puntoVisible = true; ((Timer) e.getSource()).stop(); }
            campana.repaint();
        });
        revision = new Timer(60_000, e -> revisarAvisos());
        actualizar();
    }

    /** Nombre, rol, caja y turno de la sesión actual. */
    public void actualizar() {
        Empleado e = Sesion.empleado();
        lblNombre.setText(e == null ? "Sin sesión" : e.getNombre());
        lblRol.setText(e == null ? "" : e.getRol().getEtiqueta());
        avatar.removeAll();
        avatar.add(Graficos.avatar(e == null ? "?" : e.getIniciales(), 36, Paleta.AZUL_ACERO));
        Turno t = Sesion.turno();
        lblCaja.setText(Sesion.nombreCaja() + (t != null ? " · Turno abierto" : Servicios.cajas.disponible() ? " · Sin turno" : ""));
        caja.setToolTipText(t == null ? "Toca para cambiar de caja"
            : Sesion.nombreCaja() + " · turno abierto desde " + t.getApertura().format(java.time.format.DateTimeFormatter.ofPattern("h:mm a", new java.util.Locale("es", "DO"))) + " por " + t.getEmpleadoNombre());
        revalidate(); repaint();
        if (!revision.isRunning()) revision.start();
        revisarAvisos();
    }

    public void detener() { revision.stop(); parpadeo.stop(); }

    /** Lee los avisos en segundo plano y actualiza el punto de la campana. */
    public void revisarAvisos() {
        if (revisando || !Sesion.activa()) return;
        revisando = true;
        new SwingWorker<java.util.List<MenuNotificaciones.Notificacion>, Void>() {
            @Override protected java.util.List<MenuNotificaciones.Notificacion> doInBackground() { return MenuNotificaciones.cargar(); }
            @Override protected void done() {
                revisando = false;
                try { aplicarAvisos(get()); } catch (Exception ignored) { }
            }
        }.execute();
    }

    private void aplicarAvisos(java.util.List<MenuNotificaciones.Notificacion> avisos) {
        java.util.Set<String> sinLeer = new java.util.HashSet<>();
        for (MenuNotificaciones.Notificacion n : avisos) if (MenuNotificaciones.sinLeer(n)) sinLeer.add(n.clave());
        boolean nuevos = conocidos != null && !conocidos.containsAll(sinLeer);
        conocidos = sinLeer;
        hayAvisos = !sinLeer.isEmpty() && !MenuNotificaciones.silenciado();
        campana.setToolTipText(hayAvisos ? "Notificaciones (" + sinLeer.size() + (sinLeer.size() == 1 ? " nueva)" : " nuevas)") : "Notificaciones");
        if (hayAvisos && nuevos) { pasosParpadeo = 12; puntoVisible = false; parpadeo.restart(); }
        campana.repaint();
    }

    static class ZonaActiva extends JPanel {
        private boolean activa, hover;
        private Runnable accion;
        ZonaActiva(LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setCursor(Ui.mano());
            setFocusable(true);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { if (accion != null) accion.run(); }
            });
            addKeyListener(new KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) { if ((e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) && accion != null) accion.run(); }
            });
        }
        void alClic(Runnable r) { accion = r; }
        void setActiva(boolean a) { activa = a; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            if (activa || hover) {
                Graphics2D g2 = Ui.aa(g);
                Ui.rellenarRedondeado(g2, activa ? Paleta.ENCAB_ACTIVO : new Color(0x1A2E42), 0, 0, getWidth(), getHeight(), 8);
                g2.dispose();
            }
        }
    }
}
