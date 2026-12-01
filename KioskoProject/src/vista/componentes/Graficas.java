package vista.componentes;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.JComponent;
import vista.tema.Paleta;
import vista.tema.Tipografia;


public final class Graficas {
    private Graficas() {}

    private static final Color EJE = new Color(0x8A97A4);
    private static final Color REJILLA = new Color(0xE9EDF1);
    private static final Color AYER = new Color(0x9AA8B6);

    public static double escala(double... valores) {
        double m = 0; for (double v : valores) m = Math.max(m, v);
        if (m <= 0) return 1000;
        double paso = Math.pow(10, Math.floor(Math.log10(m)));
        double r = Math.ceil(m * 1.15 / paso) * paso;
        return Math.max(1000, r);
    }


    public static JComponent ventasArea(double[] hoy, double[] ayer, String[] etiquetas, String[] etiquetasLargas) {
        double[] todo = new double[hoy.length + ayer.length];
        System.arraycopy(hoy, 0, todo, 0, hoy.length); System.arraycopy(ayer, 0, todo, hoy.length, ayer.length);
        final double maximo = escala(todo);
        return new JComponent() {
            { setPreferredSize(new Dimension(600, 300)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                int izq = 44, der = 8, arr = 54, aba = 30;
                double W = getWidth() - izq - der, H = getHeight() - arr - aba;
                g2.setFont(Tipografia.regular(11f));
                FontMetrics fm = g2.getFontMetrics();
                for (int k = 1; k <= 3; k++) {
                    double v = maximo / 3 * k, y = arr + H - v / maximo * H;
                    g2.setColor(REJILLA); g2.draw(new Line2D.Double(izq, y, izq + W, y));
                    g2.setColor(EJE); String s = Math.round(v / 1000) + "k";
                    g2.drawString(s, izq - 10 - fm.stringWidth(s), (float) y + 4);
                }
                g2.setColor(Paleta.LINEA); g2.draw(new Line2D.Double(izq, arr + H, izq + W, arr + H));
                Point2D[] pH = puntos(hoy, izq, arr, W, H, maximo), pA = puntos(ayer, izq, arr, W, H, maximo);
                Path2D area = suave(pH); area.lineTo(izq + W, arr + H); area.lineTo(izq, arr + H); area.closePath();
                g2.setPaint(new GradientPaint(0, arr, Paleta.alfa(Paleta.AZUL_ACERO, 0.28f), 0, (float) (arr + H), Paleta.alfa(Paleta.AZUL_ACERO, 0f)));
                g2.fill(area);
                g2.setColor(AYER);
                g2.setStroke(new BasicStroke(1.75f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{5, 4}, 0));
                g2.draw(suave(pA));
                g2.setColor(Paleta.AZUL_ACERO);
                g2.setStroke(new BasicStroke(2.75f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(suave(pH));
    
                int saltoEt = hoy.length > 8 ? 2 : 1;
                for (int i = 0; i < hoy.length; i += saltoEt) {
                    String s = etiquetas[i];
                    g2.setColor(EJE); g2.setFont(Tipografia.regular(11f));
                    g2.drawString(s, (float) (pH[i].getX() - fm.stringWidth(s) / 2.0), (float) (arr + H + 20));
                }
                //picos 
                int pk = 0; for (int i = 1; i < hoy.length; i++) if (hoy[i] > hoy[pk]) pk = i;
                if (hoy[pk] <= 0) { g2.dispose(); return; }
                Point2D p = pH[pk];
                g2.setColor(Paleta.VERDE);
                g2.setStroke(new BasicStroke(1.25f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[]{3, 3}, 0));
                g2.draw(new Line2D.Double(p.getX(), p.getY(), p.getX(), arr + H));
                g2.setStroke(new BasicStroke(3f));
                g2.setColor(Color.WHITE); g2.fill(new Ellipse2D.Double(p.getX() - 8, p.getY() - 8, 16, 16));
                g2.setColor(Paleta.VERDE); g2.fill(new Ellipse2D.Double(p.getX() - 6, p.getY() - 6, 12, 12));
                //globo
                String l1 = etiquetasLargas[pk], l2 = Formato.rd(hoy[pk]);
                double bw = 136, bh = 50, bx = Math.max(izq, Math.min(izq + W - bw, p.getX() - bw / 2)), by = p.getY() - bh - 14;
                Ui.rellenarRedondeado(g2, Paleta.AZUL_MARINO, bx, by, bw, bh, 8);
                Path2D flecha = new Path2D.Double(); flecha.moveTo(p.getX() - 6, by + bh); flecha.lineTo(p.getX() + 6, by + bh); flecha.lineTo(p.getX(), by + bh + 6); flecha.closePath();
                g2.fill(flecha);
                g2.setFont(Tipografia.regular(11f)); g2.setColor(new Color(0x9FB3C8));
                FontMetrics f1 = g2.getFontMetrics(); g2.drawString(l1, (float) (bx + (bw - f1.stringWidth(l1)) / 2.0), (float) by + 18);
                g2.setFont(Tipografia.bold(14f)); g2.setColor(Color.WHITE);
                FontMetrics f2 = g2.getFontMetrics(); g2.drawString(l2, (float) (bx + (bw - f2.stringWidth(l2)) / 2.0), (float) by + 38);
                g2.dispose();
            }
        };
    }

    private static Point2D[] puntos(double[] v, double x0, double y0, double W, double H, double max) {
        Point2D[] p = new Point2D[v.length];
        for (int i = 0; i < v.length; i++) p[i] = new Point2D.Double(x0 + i * W / (v.length - 1), y0 + H - v[i] / max * H);
        return p;
    }


    private static Path2D suave(Point2D[] p) {
        Path2D path = new Path2D.Double(); path.moveTo(p[0].getX(), p[0].getY());
        for (int i = 0; i < p.length - 1; i++) {
            Point2D p0 = i > 0 ? p[i - 1] : p[i], p1 = p[i], p2 = p[i + 1], p3 = i + 2 < p.length ? p[i + 2] : p2;
            path.curveTo(p1.getX() + (p2.getX() - p0.getX()) / 6, p1.getY() + (p2.getY() - p0.getY()) / 6,
                         p2.getX() - (p3.getX() - p1.getX()) / 6, p2.getY() - (p3.getY() - p1.getY()) / 6, p2.getX(), p2.getY());
        }
        return path;
    }


    public static JComponent ventasPorDia(String[] dias, String[] fechas, double[] valores) {
        final double maximo = escala(valores);
        return new JComponent() {
            { setPreferredSize(new Dimension(560, 340)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                int arr = 44, aba = 46; double W = getWidth(), H = getHeight() - arr - aba;
                double slot = W / valores.length, bw = Math.min(40, slot * 0.46);
                double suma = 0; for (double v : valores) suma += v; double prom = suma / valores.length;
                for (int i = 0; i < valores.length; i++) {
                    double cx = slot * i + slot / 2, h = valores[i] / maximo * H; boolean hoy = i == valores.length - 1;
                    Ui.rellenarRedondeado(g2, Paleta.PISTA, cx - bw / 2, arr, bw, H, 10);
                    Ui.rellenarRedondeado(g2, hoy ? Paleta.VERDE : Paleta.BARRA_SUAVE, cx - bw / 2, arr + H - h, bw, h, 10);
                    if (!hoy && h >= 24) {
                        g2.setFont(Tipografia.semibold(11f)); g2.setColor(Paleta.AZUL_PETROLEO);
                        String s = Formato.miles(valores[i]);
                        FontMetrics fm = g2.getFontMetrics(); g2.drawString(s, (float) (cx - fm.stringWidth(s) / 2.0), (float) (arr + H - h + 18));
                    } else if (hoy) {
                        String s = Formato.rd(valores[i]).replace("RD$ ", "RD$");
                        g2.setFont(Tipografia.bold(12f)); FontMetrics fm = g2.getFontMetrics();
                        double tw = fm.stringWidth(s) + 20, ty = arr + H - h - 40;
                        double tx = Math.min(W - tw - 1, Math.max(0, cx - tw / 2));
                        Ui.rellenarRedondeado(g2, Paleta.AZUL_MARINO, tx, ty, tw, 30, 8);
                        g2.setColor(Color.WHITE); g2.drawString(s, (float) (tx + 10), (float) ty + 20);
                    }
                    g2.setFont(hoy ? Tipografia.semibold(12f) : Tipografia.regular(12f)); g2.setColor(hoy ? Paleta.CARBON : Paleta.TEXTO_SUAVE);
                    FontMetrics fm = g2.getFontMetrics(); g2.drawString(dias[i], (float) (cx - fm.stringWidth(dias[i]) / 2.0), (float) (arr + H + 20));
                    g2.setFont(Tipografia.regular(11f)); g2.setColor(EJE); fm = g2.getFontMetrics();
                    g2.drawString(fechas[i], (float) (cx - fm.stringWidth(fechas[i]) / 2.0), (float) (arr + H + 36));
                }
                double py = arr + H - prom / maximo * H;
                g2.setColor(Paleta.AZUL_PETROLEO);
                g2.setStroke(new BasicStroke(1.25f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[]{5, 4}, 0));
                g2.draw(new Line2D.Double(0, py, W, py));
                if (prom <= 0) { g2.dispose(); return; }
                String s = "Promedio " + Formato.miles(prom);
                g2.setFont(Tipografia.semibold(11f)); FontMetrics fm = g2.getFontMetrics();
                double tw = fm.stringWidth(s) + 16;
                Ui.rellenarRedondeado(g2, Color.WHITE, 0, py - 26, tw, 22, 6);
                Ui.bordeRedondeado(g2, Paleta.AZUL_PETROLEO, 0, py - 26, tw, 22, 6, 1f);
                g2.setColor(Paleta.AZUL_PETROLEO); g2.drawString(s, 8f, (float) py - 11);
                g2.dispose();
            }
        };
    }


    public static JComponent barra(double proporcion, Color color, int alto) {
        return new JComponent() {
            { setPreferredSize(new Dimension(200, alto)); setMinimumSize(new Dimension(20, alto)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                int y = (getHeight() - alto) / 2;
                Ui.rellenarRedondeado(g2, Paleta.PISTA, 0, y, getWidth(), alto, alto / 2.0);
                Ui.rellenarRedondeado(g2, color, 0, y, Math.max(alto, getWidth() * proporcion), alto, alto / 2.0);
                g2.dispose();
            }
        };
    }
}
