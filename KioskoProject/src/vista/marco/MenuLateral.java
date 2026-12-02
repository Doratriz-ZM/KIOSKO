package vista.marco;

import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.componentes.Ui;
import vista.dialogos.Dialogos;
import vista.tema.*;


public class MenuLateral extends JPanel {

    private final Map<String, Item> items = new LinkedHashMap<>();

    public MenuLateral() {
        super(new Distribucion());
        setBackground(Paleta.AZUL_MARINO);
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Paleta.MENU_DIVISOR));
        String[][] secciones = {{"Inicio", "inicio"}, {"Ventas", "carrito"}, {"Productos", "paquete"}, {"Clientes", "usuarios"}, {"Comprobantes", "recibo"}, {"Reportes", "grafica"}};
        for (String[] s : secciones) agregar(s[0], s[1], () -> Navegador.ir(s[0]));
        agregar("Ajustes", "ajustes", () -> Navegador.ir("Ajustes"));
        Item salir = new Item("Salir", "salir", () -> Dialogos.confirmarSalir());
        add(salir);
    }

    private void agregar(String nombre, String icono, Runnable r) {
        Item it = new Item(nombre, icono, r);
        items.put(nombre, it);
        add(it);
    }

 
    private static final class Distribucion implements LayoutManager {
        static final int ANCHO = 104, ALTO = 76, ALTO_SALIR = 64, MIN = 40, GAP = 4, MARGEN = 12;
        @Override public void addLayoutComponent(String n, Component c) {}
        @Override public void removeLayoutComponent(Component c) {}
        @Override public Dimension preferredLayoutSize(Container p) {
            int n = p.getComponentCount();
            return new Dimension(ANCHO, MARGEN * 2 + (n - 1) * ALTO + ALTO_SALIR + n * GAP);
        }
        @Override public Dimension minimumLayoutSize(Container p) {
            return new Dimension(ANCHO, MARGEN * 2 + p.getComponentCount() * (MIN + GAP));
        }
        @Override public void layoutContainer(Container p) {
            int n = p.getComponentCount();
            if (n == 0) return;
            int disponible = p.getHeight() - MARGEN * 2 - (n - 1) * GAP;
            int alto = ALTO, altoSalir = ALTO_SALIR;
            if ((n - 1) * ALTO + ALTO_SALIR + GAP * 2 > disponible) {
                alto = Math.max(MIN, disponible / n);
                altoSalir = alto;
            }
            int y = MARGEN;
            for (int i = 0; i < n - 1; i++) {
                p.getComponent(i).setBounds(0, y, ANCHO, alto);
                y += alto + GAP;
            }
            int ySalir = Math.max(y, p.getHeight() - MARGEN - altoSalir); 
            p.getComponent(n - 1).setBounds(0, ySalir, ANCHO, altoSalir);
        }
    }

    public void activar(String nombre) {
        items.forEach((k, v) -> v.setActivo(k.equals(nombre)));
    }

    static class Item extends JComponent {
        private final String nombre, icono; private boolean activo, hover;
        Item(String nombre, String icono, Runnable r) {
            this.nombre = nombre; this.icono = icono;
            setCursor(Ui.mano());
            setFocusable(true);
            setName(nombre);
            setToolTipText(nombre);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { r.run(); }
            });
            addKeyListener(new KeyAdapter() { @Override public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) r.run(); } });
        }
        void setActivo(boolean a) { activo = a; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            if (activo) { g2.setColor(Paleta.AZUL_ACERO); g2.fillRect(0, 0, getWidth(), getHeight()); g2.setColor(Color.WHITE); g2.fillRect(0, 0, 4, getHeight()); }
            else if (hover) { g2.setColor(new Color(0x16283A)); g2.fillRect(0, 0, getWidth(), getHeight()); }
            Color c = activo ? Color.WHITE : Paleta.MENU_TEXTO;
            int h = getHeight();
            if (h < 54) {                       
                int is = 22;
                Iconos.pintar(g2, icono, (getWidth() - is) / 2, (h - is) / 2, is, c);
            } else {
                boolean chico = h < 70;
                int is = chico ? 20 : 24;
                g2.setFont(activo ? Tipografia.semibold(chico ? 11f : 12f) : Tipografia.regular(chico ? 11f : 12f));
                FontMetrics fm = g2.getFontMetrics();
                int bloque = is + (chico ? 4 : 8) + fm.getHeight();
                int y0 = (h - bloque) / 2;
                Iconos.pintar(g2, icono, (getWidth() - is) / 2, y0, is, c);
                g2.setColor(c);
                g2.drawString(nombre, (getWidth() - fm.stringWidth(nombre)) / 2f, y0 + is + (chico ? 4 : 8) + fm.getAscent());
            }
            if (isFocusOwner()) { g2.setColor(Paleta.alfa(Color.WHITE, 0.5f)); g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5); }
            g2.dispose();
        }
    }
}
