package vista.componentes;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import kiosko.vista.tema.Paleta;
import kiosko.vista.tema.Tipografia;


public final class Ui {
    private Ui() {}

    public static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    public static JLabel texto(String s, Font f, Color c) {
        JLabel l = new JLabel(s);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    public static JLabel titulo(String s) { return texto(s, Tipografia.tituloPantalla(), Paleta.CARBON); }
    public static JLabel subtitulo(String s) { return texto(s, Tipografia.regular(14f), Paleta.TEXTO_SUAVE); }
    public static JLabel tituloTarjeta(String s) { return texto(s, Tipografia.tituloTarjeta(), Paleta.CARBON); }
    public static JLabel ayuda(String s) { return texto(s, Tipografia.ayuda(), Paleta.TEXTO_SUAVE); }
    public static JLabel enlace(String s) {
        JLabel l = texto(s, Tipografia.semibold(13f), Paleta.AZUL_ACERO);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return l;
    }


    public static JLabel parrafo(String s, Font f, Color c, int ancho) {
        return texto("<html><div style='width:" + Math.round(ancho * 0.75f) + "px'>" + s + "</div></html>", f, c);
    }

    public static JPanel transparente(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    public static JComponent separador() {
        JComponent s = new JComponent() {
            @Override protected void paintComponent(Graphics g) { g.setColor(Paleta.LINEA); g.fillRect(0, 0, getWidth(), 1); }
        };
        s.setPreferredSize(new Dimension(10, 1));
        s.setMinimumSize(new Dimension(1, 1));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    public static EmptyBorder margen(int t, int l, int b, int r) { return new EmptyBorder(t, l, b, r); }

    public static void rellenarRedondeado(Graphics2D g, Color c, double x, double y, double w, double h, double r) {
        g.setColor(c);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2));
    }

    public static void bordeRedondeado(Graphics2D g, Color c, double x, double y, double w, double h, double r, float grosor) {
        g.setColor(c);
        g.setStroke(new BasicStroke(grosor));
        double o = grosor / 2.0;
        g.draw(new RoundRectangle2D.Double(x + o, y + o, w - grosor, h - grosor, r * 2, r * 2));
    }

    /** Sombra suave pintada con capas translúcidas. */
    public static void sombra(Graphics2D g, double x, double y, double w, double h, double r, int tam, float opacidad, int desplY) {
        for (int i = tam; i > 0; i--) {
            float a = opacidad * (1f - (float) i / (tam + 1)) / tam * 2.2f;
            g.setColor(new Color(15, 29, 43, Math.max(0, Math.min(255, Math.round(a * 255)))));
            g.fill(new RoundRectangle2D.Double(x - i, y - i + desplY, w + i * 2, h + i * 2, (r + i) * 2, (r + i) * 2));
        }
    }

    public static Cursor mano() { return Cursor.getPredefinedCursor(Cursor.HAND_CURSOR); }


    public static void alClic(JComponent c, Runnable r) {
        c.setCursor(mano());
        c.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { r.run(); }
        });
    }
}
