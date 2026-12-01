package vista.marco;

import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import kiosko.vista.componentes.Ui;
import kiosko.vista.dialogos.Dialogos;
import kiosko.vista.tema.*;

public class MenuLateral extends JPanel {

    private final Map<String, Item> items = new LinkedHashMap<>();

    public MenuLateral() {
        super(new MigLayout("insets 12 0 12 0, gap 4, wrap 1, fillx", "[104!]", "[][][][][][]push[][]"));
        setBackground(Paleta.AZUL_MARINO);
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Paleta.MENU_DIVISOR));
        String[][] secciones = {{"Inicio", "inicio"}, {"Ventas", "carrito"}, {"Productos", "paquete"}, {"Clientes", "usuarios"}, {"Comprobantes", "recibo"}, {"Reportes", "grafica"}};
        for (String[] s : secciones) agregar(s[0], s[1], () -> Navegador.ir(s[0]));
        agregar("Ajustes", "ajustes", () -> Navegador.ir("Ajustes"));
        Item salir = new Item("Salir", "salir", () -> Dialogos.confirmarSalir());
        add(salir, "h 64!, growx");
    }

    private void agregar(String nombre, String icono, Runnable r) {
        Item it = new Item(nombre, icono, r);
        items.put(nombre, it);
        add(it, "h 76!, growx");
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
            boolean chico = getHeight() < 70;
            int is = chico ? 20 : 24;
            Iconos.pintar(g2, icono, (getWidth() - is) / 2, chico ? 10 : 14, is, c);
            g2.setFont(activo ? Tipografia.semibold(12f) : Tipografia.regular(12f));
            g2.setColor(c);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(nombre, (getWidth() - fm.stringWidth(nombre)) / 2f, (chico ? 36 : 46) + fm.getAscent());
            if (isFocusOwner()) { g2.setColor(Paleta.alfa(Color.WHITE, 0.5f)); g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5); }
            g2.dispose();
        }
    }
}
