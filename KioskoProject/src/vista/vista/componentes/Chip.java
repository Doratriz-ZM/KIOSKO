package vista.componentes;

import java.awt.*;
import javax.swing.*;
import kiosko.vista.tema.Paleta;
import kiosko.vista.tema.Tipografia;

public class Chip extends JToggleButton {
    private Color colorActivo = Paleta.AZUL_MARINO;

    public Chip(String texto) {
        super(texto);
        setFont(Tipografia.semibold(13f));
        setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false); setOpaque(false);
        setCursor(Ui.mano());
        setMargin(new Insets(0, 12, 0, 12));
        Dimension d = super.getPreferredSize();
        setPreferredSize(new Dimension(d.width + 4, 38));
        setMinimumSize(getPreferredSize());
        addChangeListener(e -> repaint());
    }

 
    public Chip destacado() { colorActivo = Paleta.VERDE; return this; }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        boolean sel = isSelected();
        boolean verdeFijo = colorActivo.equals(Paleta.VERDE);
        Color fondo = sel || verdeFijo ? colorActivo : (getModel().isRollover() ? Paleta.GRIS_CLARO : Paleta.BLANCO);
        if (verdeFijo && !sel) fondo = Paleta.VERDE;
        Ui.rellenarRedondeado(g2, fondo, 0, 0, getWidth(), getHeight(), 8);
        if (!sel && !verdeFijo) Ui.bordeRedondeado(g2, Paleta.LINEA, 0, 0, getWidth(), getHeight(), 8, 1f);
        if (sel && verdeFijo) Ui.bordeRedondeado(g2, Paleta.AZUL_MARINO, 0, 0, getWidth(), getHeight(), 8, 2f);
        g2.dispose();
        setForeground(sel || verdeFijo ? Paleta.BLANCO : Paleta.CARBON);
        super.paintComponent(g);
    }


    public static JPanel grupo(int seleccionado, String... textos) {
        JPanel p = Ui.transparente(new net.miginfocom.swing.MigLayout("insets 0, gap 8"));
        ButtonGroup bg = new ButtonGroup();
        for (int i = 0; i < textos.length; i++) {
            Chip c = new Chip(textos[i]);
            if (i == seleccionado) c.setSelected(true);
            bg.add(c); p.add(c);
        }
        return p;
    }
}
