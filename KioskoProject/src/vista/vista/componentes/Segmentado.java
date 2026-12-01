package vista.componentes;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.JComponent;
import kiosko.vista.tema.Paleta;
import kiosko.vista.tema.Tipografia;


public class Segmentado extends JComponent {
    private final String[] opciones;
    private int seleccion;
    private final List<IntConsumer> oyentes = new ArrayList<>();

    public Segmentado(int seleccion, String... opciones) {
        this.opciones = opciones;
        this.seleccion = seleccion;
        setCursor(Ui.mano());
        setFocusable(true);
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                int w = (getWidth() - 8) / opciones.length;
                int i = Math.max(0, Math.min(opciones.length - 1, (e.getX() - 4) / Math.max(1, w)));
                seleccionar(i);
            }
        });
    }

    public void seleccionar(int i) {
        if (i == seleccion) return;
        seleccion = i; repaint();
        for (IntConsumer o : oyentes) o.accept(i);
    }

    public int seleccion() { return seleccion; }
    public Segmentado alCambiar(IntConsumer c) { oyentes.add(c); return this; }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(Tipografia.semibold(13f));
        int max = 0; for (String o : opciones) max = Math.max(max, fm.stringWidth(o));
        return new Dimension(8 + opciones.length * (max + 36), 44);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int h = getHeight();
        Ui.rellenarRedondeado(g2, Paleta.GRIS_CLARO, 0, 0, getWidth(), h, 8);
        double w = (getWidth() - 8.0) / opciones.length;
        for (int i = 0; i < opciones.length; i++) {
            double x = 4 + i * w;
            if (i == seleccion) {
                Ui.sombra(g2, x, 4, w, h - 8, 6, 2, 0.10f, 1);
                Ui.rellenarRedondeado(g2, Paleta.BLANCO, x, 4, w, h - 8, 6);
            }
            Font f = i == seleccion ? Tipografia.semibold(13f) : Tipografia.regular(13f);
            g2.setFont(f);
            g2.setColor(i == seleccion ? Paleta.CARBON : Paleta.TEXTO_SUAVE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(opciones[i], (float) (x + (w - fm.stringWidth(opciones[i])) / 2), (h - fm.getHeight()) / 2f + fm.getAscent());
        }
        g2.dispose();
    }
}
