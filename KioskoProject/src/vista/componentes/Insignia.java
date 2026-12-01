package vista.componentes;

import java.awt.*;
import javax.swing.JComponent;
import repository.AlmacenDatos.EstadoDGII;
import vista.tema.Iconos;
import vista.tema.Paleta;
import vista.tema.Tipografia;


public class Insignia extends JComponent {
    private final String texto; private final String icono;
    private final Color fondo, borde, color;
    private final Font fuente; private final int padX, padY, radio;

    public Insignia(String texto, String icono, Color fondo, Color borde, Color color, Font fuente, int padX, int padY, int radio) {
        this.texto = texto; this.icono = icono; this.fondo = fondo; this.borde = borde; this.color = color;
        this.fuente = fuente; this.padX = padX; this.padY = padY; this.radio = radio;
        setOpaque(false);
        setName(texto);
    }

    public static Insignia estado(EstadoDGII e) {
        switch (e) {
            case ACEPTADO: return new Insignia("Aceptado", "ok", Paleta.OK_FONDO, Paleta.OK_BORDE, Paleta.OK_TEXTO, Tipografia.semibold(12f), 8, 4, 6);
            case PROCESANDO: return new Insignia("Procesando", "reloj", Paleta.PROC_FONDO, Paleta.PROC_BORDE, Paleta.PROC_TEXTO, Tipografia.semibold(12f), 8, 4, 6);
            case RECHAZADO: return new Insignia("Rechazado", "error", Paleta.ERR_FONDO, Paleta.ERR_BORDE, Paleta.ERR_TEXTO, Tipografia.semibold(12f), 8, 4, 6);
            case ANULADO: return new Insignia("Anulado", "cerrar", Paleta.GRIS_CLARO, Paleta.LINEA, Paleta.TEXTO_SUAVE, Tipografia.semibold(12f), 8, 4, 6);
            default: return new Insignia("Condicional", "alerta", Paleta.COND_FONDO, Paleta.COND_BORDE, Paleta.COND_TEXTO, Tipografia.semibold(12f), 8, 4, 6);
        }
    }

    public static Insignia suave(String texto, Color fondo, Color color) { return new Insignia(texto, null, fondo, null, color, Tipografia.semibold(11f), 8, 3, 6); }
    public static Insignia contorno(String texto, Color color) { return new Insignia(texto, null, Paleta.BLANCO, Paleta.LINEA, color, Tipografia.semibold(11f), 7, 2, 6); }
    public static Insignia solida(String texto, String icono, Color fondo) { return new Insignia(texto, icono, fondo, null, Paleta.BLANCO, Tipografia.semibold(12f), 12, 7, 6); }
    public static Insignia exento() { return contorno("Exento", Paleta.TEXTO_SUAVE); }
    public static Insignia stockBajo(int n) { return new Insignia("Stock " + n, null, Paleta.COND_FONDO, null, Paleta.COND_TEXTO, Tipografia.semibold(10f), 6, 2, 5); }
    public static Insignia tipoEcf(String tipo) {
        return "31".equals(tipo) ? suave("31 · Crédito fiscal", Paleta.ACERO_SUAVE, Paleta.AZUL_ACERO) : suave("32 · Consumo", Paleta.GRIS_CLARO, Paleta.TEXTO_SUAVE);
    }

    private int anchoIcono() { return icono == null ? 0 : (int) (fuente.getSize2D() + 2) + 6; }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(fuente);
        return new Dimension(padX * 2 + anchoIcono() + fm.stringWidth(texto), padY * 2 + fm.getAscent() + fm.getDescent());
    }
    @Override public Dimension getMinimumSize() { return getPreferredSize(); }
    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        Dimension d = getPreferredSize();
        int y0 = (getHeight() - d.height) / 2;
        Ui.rellenarRedondeado(g2, fondo, 0, y0, d.width, d.height, radio);
        if (borde != null) Ui.bordeRedondeado(g2, borde, 0, y0, d.width, d.height, radio, 1f);
        int x = padX;
        int is = (int) (fuente.getSize2D() + 2);
        if (icono != null) { Iconos.pintar(g2, icono, x, y0 + (d.height - is) / 2, is, color); x += is + 6; }
        g2.setFont(fuente); g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, x, y0 + padY + fm.getAscent());
        g2.dispose();
    }
}
