package vista.componentes;

import java.awt.*;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import kiosko.vista.tema.Paleta;


public class Tarjeta extends JPanel {
    private final int radio;
    private final int margenSombra;
    private final float opacidadSombra;
    private final int desplazamiento;
    private Color fondo = Paleta.BLANCO;
    private Color borde = Paleta.LINEA;
    private float grosorBorde = 1f;
    private boolean recortar;

    public Tarjeta(LayoutManager lm) { this(lm, 12, 3, 0.10f, 1); }

    public Tarjeta(LayoutManager lm, int radio, int margenSombra, float opacidadSombra, int desplazamiento) {
        super(lm);
        this.radio = radio;
        this.margenSombra = margenSombra;
        this.opacidadSombra = opacidadSombra;
        this.desplazamiento = desplazamiento;
        setOpaque(false);
        setBorder(new EmptyBorder(margenSombra, margenSombra, margenSombra, margenSombra));
    }


    public static Tarjeta flotante(LayoutManager lm, int radio) { return new Tarjeta(lm, radio, 18, 0.28f, 8); }

   
    public Tarjeta relleno(int t, int l, int b, int r) {
        setBorder(new EmptyBorder(margenSombra + t, margenSombra + l, margenSombra + b, margenSombra + r));
        return this;
    }

    public Tarjeta fondo(Color c) { this.fondo = c; repaint(); return this; }
    public Tarjeta borde(Color c, float grosor) { this.borde = c; this.grosorBorde = grosor; repaint(); return this; }
    public int margenSombra() { return margenSombra; }


    public Tarjeta recortar() { recortar = true; return this; }

    @Override 
    protected void paintChildren(Graphics g) {
        if (!recortar) { super.paintChildren(g); return; }
        Graphics2D g2 = (Graphics2D) g.create();
        int m = margenSombra;
        g2.clip(new java.awt.geom.RoundRectangle2D.Double(m, m, getWidth() - m * 2, getHeight() - m * 2, radio * 2, radio * 2));
        super.paintChildren(g2);
        g2.dispose();
        Graphics2D g3 = Ui.aa(g);
        if (borde != null) Ui.bordeRedondeado(g3, borde, m, m, getWidth() - m * 2, getHeight() - m * 2, radio, grosorBorde);
        g3.dispose();
    }

    @Override 
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int m = margenSombra, w = getWidth() - m * 2, h = getHeight() - m * 2;
        if (margenSombra > 0) Ui.sombra(g2, m, m, w, h, radio, Math.max(2, margenSombra - 2), opacidadSombra, desplazamiento);
        Ui.rellenarRedondeado(g2, fondo, m, m, w, h, radio);
        if (borde != null) Ui.bordeRedondeado(g2, borde, m, m, w, h, radio, grosorBorde);
        g2.dispose();
    }
}
