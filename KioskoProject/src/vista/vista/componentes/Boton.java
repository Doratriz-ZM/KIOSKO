package vista.componentes;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import kiosko.vista.tema.Iconos;
import kiosko.vista.tema.Paleta;
import kiosko.vista.tema.Tipografia;


public class Boton extends JButton {

    public enum Tipo { PRIMARIO, SECUNDARIO, OSCURO, CONTORNO, CONTORNO_ACERO, SUAVE, SUAVE_VERDE, PELIGRO, FANTASMA }

    private final Tipo tipo;
    private final int radio;
    private boolean hover, presionado;

    public Boton(String texto, Tipo tipo) { this(texto, null, tipo, 44); }
    public Boton(String texto, String icono, Tipo tipo) { this(texto, icono, tipo, 44); }

    public Boton(String texto, String icono, Tipo tipo, int alto) {
        super(texto);
        this.tipo = tipo;
        this.radio = 8;
        setFont(alto >= 52 ? Tipografia.bold(16f) : (alto <= 40 ? Tipografia.semibold(14f) : Tipografia.semibold(15f)));
        setForeground(colorTexto());
        if (icono != null) {
            setIcon(Iconos.de(icono, alto >= 52 ? 20 : 18, colorTexto()));
            setIconTextGap(8);
        }
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Ui.mano());
        setRolloverEnabled(true);
        setMargin(new Insets(0, 16, 0, 16));
        Dimension d = super.getPreferredSize();
        int ancho = (texto == null || texto.isEmpty()) ? alto : Math.max(d.width + 8, 96);
        setPreferredSize(new Dimension(ancho, alto));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; presionado = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { presionado = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { presionado = false; repaint(); }
        });
    }

    public static Boton icono(String icono, Tipo tipo, int tam, String descripcion) {
        Boton b = new Boton("", null, tipo, tam);
        b.setIcon(Iconos.de(icono, tam >= 44 ? 20 : 18, b.colorTexto()));
        b.setToolTipText(descripcion);
        b.getAccessibleContext().setAccessibleName(descripcion);
        b.setPreferredSize(new Dimension(tam, tam));
        return b;
    }

    public Boton ancho(int w) { setPreferredSize(new Dimension(w, getPreferredSize().height)); return this; }

    Color colorTexto() {
        switch (tipo) {
            case CONTORNO: case SUAVE: case FANTASMA: return Paleta.CARBON;
            case CONTORNO_ACERO: return Paleta.AZUL_ACERO;
            case SUAVE_VERDE: return Paleta.VERDE;
            case PELIGRO: return Paleta.ERR_TEXTO;
            default: return Paleta.BLANCO;
        }
    }

    private Color colorFondo() {
        switch (tipo) {
            case PRIMARIO: return Paleta.VERDE;
            case SECUNDARIO: return Paleta.AZUL_ACERO;
            case OSCURO: return Paleta.AZUL_MARINO;
            case SUAVE: return Paleta.GRIS_CLARO;
            case SUAVE_VERDE: return Paleta.VERDE_SUAVE;
            case PELIGRO: return Paleta.ERR_FONDO;
            case FANTASMA: return null;
            default: return Paleta.BLANCO;
        }
    }

    private Color colorBorde() {
        switch (tipo) {
            case CONTORNO: return Paleta.LINEA;
            case CONTORNO_ACERO: return Paleta.AZUL_ACERO;
            case PELIGRO: return Paleta.ERR_BORDE;
            default: return null;
        }
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        Color f = colorFondo();
        if (f != null) {
            if (!isEnabled()) f = Paleta.alfa(f, 0.5f);
            else if (presionado) f = mezclar(f, Color.BLACK, 0.12f);
            else if (hover) f = (f.equals(Paleta.BLANCO) || f.equals(Paleta.GRIS_CLARO)) ? mezclar(f, Paleta.AZUL_MARINO, 0.05f) : mezclar(f, Color.WHITE, 0.08f);
            Ui.rellenarRedondeado(g2, f, 0, 0, getWidth(), getHeight(), radio);
        } else if (hover) {
            Ui.rellenarRedondeado(g2, Paleta.GRIS_CLARO, 0, 0, getWidth(), getHeight(), radio);
        }
        Color b = colorBorde();
        if (b != null) Ui.bordeRedondeado(g2, b, 0, 0, getWidth(), getHeight(), radio, 1f);
        if (isFocusOwner()) Ui.bordeRedondeado(g2, Paleta.alfa(Paleta.AZUL_ACERO, 0.6f), 0, 0, getWidth(), getHeight(), radio, 2f);
        g2.dispose();
        super.paintComponent(g);
    }

    static Color mezclar(Color a, Color b, float t) {
        return new Color(Math.round(a.getRed() * (1 - t) + b.getRed() * t), Math.round(a.getGreen() * (1 - t) + b.getGreen() * t), Math.round(a.getBlue() * (1 - t) + b.getBlue() * t));
    }
}
