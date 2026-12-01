package vista.marco;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.componentes.*;
import vista.dialogos.MenuCuenta;
import vista.dialogos.MenuNotificaciones;
import vista.tema.*;


public class Encabezado extends JPanel {

    private final ZonaActiva campana;
    private final ZonaActiva cuenta;

    public Encabezado() {
        super(new MigLayout("insets 0 24 0 12, gap 0, fill", "[]push[]16[]8[]", "[64!]"));
        setBackground(Paleta.AZUL_MARINO);

        add(Graficos.logo(30, true, new Color(0xEEF0F2)));

        //tuerbi de ka caaha
        Bloque caja = new Bloque(new MigLayout("insets 6 10 6 10, gap 6"), new Color(0x1F3A52), 6).borde(new Color(0x2E5270));
        caja.add(new JLabel(Iconos.de("efectivo", 14, new Color(0xBFE3CC))));
        caja.add(Ui.texto("Caja 1 · Turno abierto", Tipografia.semibold(12f), new Color(0xBFE3CC)));
        caja.setToolTipText("Caja 1 · turno abierto desde 8:02 a. m.");
        add(caja);

        //avisos 
        
        campana = new ZonaActiva(new MigLayout("insets 0, align center center"));
        JComponent iconoCampana = new JComponent() {
            { setPreferredSize(new Dimension(24, 24)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                Iconos.pintar(g2, "campana", 2, 2, 20, Color.WHITE);
                g2.setColor(Paleta.AZUL_MARINO); g2.fillOval(13, 0, 11, 11);
                g2.setColor(Paleta.VERDE); g2.fillOval(15, 2, 7, 7);
                g2.dispose();
            }
        };
        campana.add(iconoCampana);
        campana.setPreferredSize(new Dimension(44, 40));
        campana.setToolTipText("Notificaciones (4 nuevas)");
        campana.getAccessibleContext().setAccessibleName("Notificaciones");
        campana.alClic(() -> {
            campana.setActiva(true);
            Point p = SwingUtilities.convertPoint(campana, campana.getWidth() / 2, campana.getHeight(), Navegador.marco().getLayeredPane());
            Navegador.menu(new MenuNotificaciones(), p.x + 172, p.y - 4, p.x, () -> campana.setActiva(false));
        });
        add(campana);

        // Cuenta
        cuenta = new ZonaActiva(new MigLayout("insets 4 8 4 8, gap 10", "[][]14[]"));
        cuenta.add(Graficos.avatar("JP", 36, Paleta.AZUL_ACERO));
        JPanel nombre = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        nombre.add(Ui.texto("José Pedro", Tipografia.semibold(13f), Color.WHITE));
        nombre.add(Ui.texto("Cajero", Tipografia.regular(12f), new Color(0x9FB3C8)));
        cuenta.add(nombre);
        cuenta.add(new JLabel(Iconos.de("menu", 20, Color.WHITE)));
        cuenta.getAccessibleContext().setAccessibleName("Menú de la cuenta");
        cuenta.alClic(() -> {
            cuenta.setActiva(true);
            Point p = SwingUtilities.convertPoint(cuenta, cuenta.getWidth(), cuenta.getHeight(), Navegador.marco().getLayeredPane());
            Navegador.menu(new MenuCuenta(), p.x + 8, p.y - 4, p.x - 24, () -> cuenta.setActiva(false));
        });
        add(cuenta);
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
