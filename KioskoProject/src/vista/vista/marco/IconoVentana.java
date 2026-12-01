package kiosko.vista.marco;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import kiosko.vista.tema.Ilustraciones;
import kiosko.vista.tema.SvgMini;

/** Genera el icono de la ventana a partir del logo vectorial. */
final class IconoVentana {
    private IconoVentana() {}

    static List<Image> imagenes() {
        List<Image> l = new ArrayList<>();
        for (int s : new int[]{16, 24, 32, 48, 64, 128, 256}) {
            BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setColor(new Color(0x0F1D2B));
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.fillRoundRect(0, 0, s, s, s / 4, s / 4);
            double m = s * 0.14;
            SvgMini.dibujar(g, Ilustraciones.LOGO, Ilustraciones.LOGO_VB, m, m, s - 2 * m, s - 2 * m, null, 1);
            g.dispose();
            l.add(img);
        }
        return l;
    }
}
