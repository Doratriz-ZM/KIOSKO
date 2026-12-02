package vista.tema;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;


public final class Logos {
    private Logos() {}

    public static final String VERTICAL = "LOGO - KIOSKO POS - VERTICAL.png";
    public static final String HORIZONTAL = "LOGO - KIOSKO POS - HORIZONTAL.png";
    public static final String BLANCO = "LOGO - KIOSKO POS - BLANCO.png";

    private static final Map<String, BufferedImage> originales = new HashMap<>();


    public static ImageIcon icono(String archivo, int alto) {
        BufferedImage o = original(archivo);
        if (o == null) return null;
        int w = Math.max(1, Math.round(o.getWidth() * (alto / (float) o.getHeight())));
        
        double[] escalas = {1, 1.25, 1.5, 1.75, 2};
        Image[] v = new Image[escalas.length];
        for (int i = 0; i < escalas.length; i++) v[i] = escalar(o, (int) Math.round(w * escalas[i]), (int) Math.round(alto * escalas[i]));
        return new ImageIcon(new java.awt.image.BaseMultiResolutionImage(v));
    }


    public static JComponent componente(String archivo, int alto) {
        ImageIcon ic = icono(archivo, alto);
        if (ic != null) return new JLabel(ic);
        return vista.componentes.Graficos.logo(Math.max(24, alto / 3), true, Paleta.AZUL_MARINO);
    }

    private static synchronized BufferedImage original(String archivo) {
        if (originales.containsKey(archivo)) return originales.get(archivo);
        BufferedImage img = null;
        try (InputStream in = Logos.class.getResourceAsStream("/vista/tema/img/" + archivo)) {
            if (in != null) img = ImageIO.read(in);
        } catch (Exception ignored) { }
        if (img == null) {
            for (Path p : new Path[]{Path.of("src", "vista", "tema", "img", archivo), Path.of("vista", "tema", "img", archivo)}) {
                try { if (Files.exists(p)) { img = ImageIO.read(p.toFile()); break; } } catch (Exception ignored) { }
            }
        }
        if (img != null) img = recortar(reducir(img, 900));
        originales.put(archivo, img);
        return img;
    }

    private static BufferedImage reducir(BufferedImage img, int max) {
        if (img.getWidth() <= max && img.getHeight() <= max) return img;
        double f = max / (double) Math.max(img.getWidth(), img.getHeight());
        return escalar(img, (int) Math.round(img.getWidth() * f), (int) Math.round(img.getHeight() * f));
    }

    private static BufferedImage recortar(BufferedImage img) {
        int x0 = img.getWidth(), y0 = img.getHeight(), x1 = -1, y1 = -1;
        for (int y = 0; y < img.getHeight(); y++)
            for (int x = 0; x < img.getWidth(); x++)
                if ((img.getRGB(x, y) >>> 24) > 16) { x0 = Math.min(x0, x); y0 = Math.min(y0, y); x1 = Math.max(x1, x); y1 = Math.max(y1, y); }
        if (x1 < 0) return img;
        return img.getSubimage(x0, y0, x1 - x0 + 1, y1 - y0 + 1);
    }


    private static BufferedImage escalar(BufferedImage src, int w, int h) {
        BufferedImage cur = src;
        int cw = src.getWidth(), ch = src.getHeight();
        do {
            cw = Math.max(w, cw / 2); ch = Math.max(h, ch / 2);
            if (cw < w * 2 && ch < h * 2) { cw = w; ch = h; }
            BufferedImage t = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = t.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(cur, 0, 0, cw, ch, null);
            g.dispose();
            cur = t;
        } while (cw != w || ch != h);
        return cur;
    }
}
