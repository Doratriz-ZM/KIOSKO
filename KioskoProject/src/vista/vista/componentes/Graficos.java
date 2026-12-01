package vista.componentes;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import kiosko.vista.datos.DatosDemo.Producto;
import kiosko.vista.tema.*;

public final class Graficos {
    private Graficos() {}

   public static JComponent logo(int tam, boolean conNombre, Color colorNombre) {
        return new JComponent() {
            final Font f = Tipografia.semibold(tam * 0.72f);
            { setPreferredSize(new Dimension(conNombre ? tam + 10 + getFontMetrics(f).stringWidth("Kiosko") : tam, tam)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                int y = (getHeight() - tam) / 2;
                SvgMini.dibujar(g2, Ilustraciones.LOGO, Ilustraciones.LOGO_VB, 0, y, tam, tam, null, 1);
                if (conNombre) {
                    g2.setFont(f); g2.setColor(colorNombre);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString("Kiosko", tam + 10, (getHeight() - fm.getHeight()) / 2f + fm.getAscent());
                }
                g2.dispose();
            }
        };
    }

   public static JComponent avatar(String iniciales, int tam, Color fondo) {
        return new JComponent() {
            { setPreferredSize(new Dimension(tam, tam)); setMinimumSize(new Dimension(tam, tam)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(fondo); g2.fillOval(0, 0, tam, tam);
                g2.setFont(Tipografia.semibold(tam * 0.36f)); g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(iniciales, (tam - fm.stringWidth(iniciales)) / 2f, (tam - fm.getHeight()) / 2f + fm.getAscent());
                g2.dispose();
            }
        };
    }

   public static JComponent iconoEnRecuadro(String icono, int tam, int tamIcono, Color fondo, Color color, int radio) {
        return new JComponent() {
            { setPreferredSize(new Dimension(tam, tam)); setMinimumSize(new Dimension(tam, tam)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                Ui.rellenarRedondeado(g2, fondo, 0, 0, tam, tam, radio);
                Iconos.pintar(g2, icono, (tam - tamIcono) / 2, (tam - tamIcono) / 2, tamIcono, color);
                g2.dispose();
            }
        };
    }

   
    private static final Map<String, BufferedImage> FOTOS = new HashMap<>();

    public static BufferedImage foto(String clave) {
        return FOTOS.computeIfAbsent(clave, k -> {
            try {
                for (String ext : new String[]{".jpg", ".png", ".jpeg"}) {
                    for (String base : new String[]{"recursos/productos/", "vista/recursos/productos/"}) {
                        File f = new File(base + k + ext);
                        if (f.exists()) return ImageIO.read(f);
                    }
                    java.net.URL u = Graficos.class.getResource("/productos/" + k + ext);
                    if (u != null) return ImageIO.read(u);
                }
            } catch (Exception ignorado) { }
            return null;
        });
    }

   public static JComponent fotoProducto(Producto p, int w, int h, int radio) {
        return new JComponent() {
            { setPreferredSize(new Dimension(w, h)); setMinimumSize(new Dimension(w, h)); setName(p.nombre()); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                int W = getWidth(), H = getHeight();
                Shape clip = new RoundRectangle2D.Double(0, 0, W, H, radio * 2, radio * 2);
                BufferedImage img = foto(p.foto());
                Ui.rellenarRedondeado(g2, img != null ? Color.WHITE : Paleta.GRIS_CLARO, 0, 0, W, H, radio);
                g2.setClip(clip);
                if (img != null) {
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    double s = Math.min((double) (W - 4) / img.getWidth(), (double) (H - 4) / img.getHeight());
                    int iw = (int) (img.getWidth() * s), ih = (int) (img.getHeight() * s);
                    g2.drawImage(img, (W - iw) / 2, (H - ih) / 2, iw, ih, null);
                } else {
                    int t = (int) (Math.min(W, H) * 0.8);
                    SvgMini.dibujar(g2, p.ilustracion(), Ilustraciones.VB64, (W - t) / 2.0, (H - t) / 2.0, t, t, null, 1);
                }
                g2.setClip(null);
                Ui.bordeRedondeado(g2, Paleta.LINEA, 0, 0, W, H, radio, 1f);
                g2.dispose();
            }
        };
    }
}
