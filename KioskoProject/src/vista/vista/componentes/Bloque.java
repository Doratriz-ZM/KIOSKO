package vista.componentes;

import java.awt.*;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import kiosko.vista.tema.Paleta;

public class Bloque extends JPanel {
    private Color fondo; private Color borde; private final int radio; private float grosor = 1f; private Color barraIzq;

    public Bloque(LayoutManager lm, Color fondo, int radio) {
        super(lm);
        this.fondo = fondo; this.radio = radio;
        setOpaque(false);
    }

    public Bloque relleno(int t, int l, int b, int r) { setBorder(new EmptyBorder(t, l, b, r)); return this; }
    public Bloque borde(Color c) { borde = c; return this; }
    public Bloque borde(Color c, float g) { borde = c; grosor = g; return this; }
    public Bloque fondo(Color c) { fondo = c; repaint(); return this; }

    public Bloque barraIzquierda(Color c) { barraIzq = c; return this; }


    public Bloque discontinuo() { discontinuo = true; return this; }
    private boolean discontinuo;

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        if (fondo != null) Ui.rellenarRedondeado(g2, fondo, 0, 0, getWidth(), getHeight(), radio);
        if (barraIzq != null) { g2.setColor(barraIzq); g2.fillRect(0, 0, 3, getHeight()); }
        if (borde != null) {
            if (discontinuo) {
                g2.setColor(borde);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 4f}, 0f));
                g2.draw(new java.awt.geom.RoundRectangle2D.Double(0.75, 0.75, getWidth() - 1.5, getHeight() - 1.5, radio * 2, radio * 2));
            } else Ui.bordeRedondeado(g2, borde, 0, 0, getWidth(), getHeight(), radio, grosor);
        }
        g2.dispose();
    }

    public static Bloque gris(LayoutManager lm) { return new Bloque(lm, Paleta.GRIS_CLARO, 10); }
}
