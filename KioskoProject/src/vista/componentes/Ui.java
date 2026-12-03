package vista.componentes;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import vista.tema.Paleta;
import vista.tema.Tipografia;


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
        Parrafo p = new Parrafo("<html>" + s + "</html>", ancho);
        p.setFont(f); p.setForeground(c);
        return p;
    }

    static final class Parrafo extends JLabel {
        private final int ancho;
        private int ultimoAncho = -1;
        Parrafo(String html, int ancho) { super(html); this.ancho = ancho; setVerticalAlignment(TOP); }

        private int altoPara(int w) {
            javax.swing.text.View v = (javax.swing.text.View) getClientProperty(javax.swing.plaf.basic.BasicHTML.propertyKey);
            Insets in = getInsets();
            if (v == null) return super.getPreferredSize().height;
            v.setSize(Math.max(1, w - in.left - in.right), 0);
            return (int) Math.ceil(v.getPreferredSpan(javax.swing.text.View.Y_AXIS)) + in.top + in.bottom;
        }
        @Override public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) return super.getPreferredSize();
            int w = getWidth() > 0 ? getWidth() : ancho;
            return new Dimension(ancho, altoPara(Math.min(w, ancho)));
        }
        @Override public Dimension getMinimumSize() {
            if (isMinimumSizeSet()) return super.getMinimumSize();
            int w = getWidth() > 0 ? getWidth() : ancho;
            return new Dimension(Math.min(60, ancho), altoPara(Math.min(w, ancho)));
        }
        @Override public void setBounds(int x, int y, int w, int h) {
            super.setBounds(x, y, w, h);
            if (w != ultimoAncho) {
                ultimoAncho = w;
                if (altoPara(Math.min(w, ancho)) != h) SwingUtilities.invokeLater(() -> { invalidate(); Container p = getParent(); if (p != null) { p.revalidate(); p.repaint(); } });
            }
        }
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
