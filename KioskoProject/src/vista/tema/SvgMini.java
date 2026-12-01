package vista.tema;

import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import java.util.regex.*;


public final class SvgMini {

    public static final class Elemento {
        final Shape forma; final Color relleno; final Color trazo; final float grosor; final float opacidad; final boolean usaColorActual;
        Elemento(Shape f, Color r, Color t, float g, float o, boolean actual) { forma = f; relleno = r; trazo = t; grosor = g; opacidad = o; usaColorActual = actual; }
    }

    private static final Map<String, List<Elemento>> CACHE = new HashMap<>();
    private static final Pattern ELEM = Pattern.compile("<(path|circle|ellipse|rect|line|polyline|polygon)\\b([^>]*)/?>");
    private static final Pattern ATTR = Pattern.compile("([a-zA-Z0-9-]+)=\"([^\"]*)\"");

    private SvgMini() {}

    public static List<Elemento> parsear(String markup) {
        return CACHE.computeIfAbsent(markup, SvgMini::parsearSinCache);
    }

    private static List<Elemento> parsearSinCache(String markup) {
        List<Elemento> out = new ArrayList<>();
        Matcher m = ELEM.matcher(markup);
        while (m.find()) {
            String tag = m.group(1);
            Map<String, String> a = new HashMap<>();
            Matcher am = ATTR.matcher(m.group(2));
            while (am.find()) a.put(am.group(1), am.group(2));
            Shape s = forma(tag, a);
            if (s == null) continue;
            String tr = a.get("transform");
            if (tr != null && tr.startsWith("rotate(")) {
                double[] v = nums(tr.substring(7, tr.length() - 1));
                AffineTransform at = v.length >= 3 ? AffineTransform.getRotateInstance(Math.toRadians(v[0]), v[1], v[2])
                                                   : AffineTransform.getRotateInstance(Math.toRadians(v[0]));
                s = at.createTransformedShape(s);
            }
            String fill = a.get("fill"), stroke = a.get("stroke");
            boolean actual = fill == null && stroke == null;
            Color relleno = color(fill);
            Color trazo = color(stroke);
            float g = a.containsKey("stroke-width") ? Float.parseFloat(a.get("stroke-width")) : -1f;
            float op = a.containsKey("opacity") ? Float.parseFloat(a.get("opacity")) : 1f;
            out.add(new Elemento(s, relleno, trazo, g, op, actual));
        }
        return out;
    }

    private static Color color(String v) {
        if (v == null || v.equals("none")) return null;
        if (v.startsWith("#")) {
            String h = v.substring(1);
            if (h.length() == 3) h = "" + h.charAt(0) + h.charAt(0) + h.charAt(1) + h.charAt(1) + h.charAt(2) + h.charAt(2);
            return new Color(Integer.parseInt(h, 16));
        }
        return null;
    }

    private static double d(Map<String, String> a, String k) { String v = a.get(k); return v == null ? 0 : Double.parseDouble(v); }

    private static Shape forma(String tag, Map<String, String> a) {
        switch (tag) {
            case "path": return path(a.getOrDefault("d", ""));
            case "circle": { double r = d(a, "r"); return new Ellipse2D.Double(d(a, "cx") - r, d(a, "cy") - r, 2 * r, 2 * r); }
            case "ellipse": { double rx = d(a, "rx"), ry = d(a, "ry"); return new Ellipse2D.Double(d(a, "cx") - rx, d(a, "cy") - ry, 2 * rx, 2 * ry); }
            case "rect": {
                double rx = a.containsKey("rx") ? d(a, "rx") : d(a, "ry");
                return rx > 0 ? new RoundRectangle2D.Double(d(a, "x"), d(a, "y"), d(a, "width"), d(a, "height"), rx * 2, rx * 2)
                              : new Rectangle2D.Double(d(a, "x"), d(a, "y"), d(a, "width"), d(a, "height"));
            }
            case "line": return new Line2D.Double(d(a, "x1"), d(a, "y1"), d(a, "x2"), d(a, "y2"));
            case "polyline": case "polygon": {
                double[] p = nums(a.getOrDefault("points", ""));
                Path2D.Double path = new Path2D.Double();
                for (int i = 0; i + 1 < p.length; i += 2) { if (i == 0) path.moveTo(p[i], p[i + 1]); else path.lineTo(p[i], p[i + 1]); }
                if (tag.equals("polygon")) path.closePath();
                return path;
            }
        }
        return null;
    }

    private static final Pattern NUM = Pattern.compile("-?(?:\\d+\\.?\\d*|\\.\\d+)(?:[eE][-+]?\\d+)?");

    private static double[] nums(String s) {
        Matcher m = NUM.matcher(s); List<Double> l = new ArrayList<>();
        while (m.find()) l.add(Double.parseDouble(m.group()));
        double[] r = new double[l.size()]; for (int i = 0; i < r.length; i++) r[i] = l.get(i); return r;
    }

   
    public static Path2D path(String d) {
        Path2D.Double p = new Path2D.Double();
        Matcher m = Pattern.compile("([MmLlHhVvCcSsQqTtAaZz])|(-?(?:\\d+\\.?\\d*|\\.\\d+)(?:[eE][-+]?\\d+)?)").matcher(d);
        List<Object> tk = new ArrayList<>();
        while (m.find()) { if (m.group(1) != null) tk.add(m.group(1).charAt(0)); else tk.add(Double.parseDouble(m.group(2))); }
        double x = 0, y = 0, sx = 0, sy = 0, cx2 = 0, cy2 = 0; char cmd = 'M', prev = ' ';
        int i = 0;
        while (i < tk.size()) {
            if (tk.get(i) instanceof Character) { cmd = (Character) tk.get(i++); if (cmd == 'Z' || cmd == 'z') { p.closePath(); x = sx; y = sy; prev = cmd; continue; } }
            boolean rel = Character.isLowerCase(cmd); char C = Character.toUpperCase(cmd);
            double ox = rel ? x : 0, oy = rel ? y : 0;
            switch (C) {
                case 'M': x = ox + n(tk, i++); y = oy + n(tk, i++); p.moveTo(x, y); sx = x; sy = y; cmd = rel ? 'l' : 'L'; break;
                case 'L': x = ox + n(tk, i++); y = oy + n(tk, i++); p.lineTo(x, y); break;
                case 'H': x = (rel ? x : 0) + n(tk, i++); p.lineTo(x, y); break;
                case 'V': y = (rel ? y : 0) + n(tk, i++); p.lineTo(x, y); break;
                case 'C': { double a1 = ox + n(tk, i++), b1 = oy + n(tk, i++), a2 = ox + n(tk, i++), b2 = oy + n(tk, i++); x = ox + n(tk, i++); y = oy + n(tk, i++); p.curveTo(a1, b1, a2, b2, x, y); cx2 = a2; cy2 = b2; break; }
                case 'S': { double a1 = (prev == 'C' || prev == 'S') ? 2 * x - cx2 : x, b1 = (prev == 'C' || prev == 'S') ? 2 * y - cy2 : y;
                    double a2 = ox + n(tk, i++), b2 = oy + n(tk, i++); x = ox + n(tk, i++); y = oy + n(tk, i++); p.curveTo(a1, b1, a2, b2, x, y); cx2 = a2; cy2 = b2; break; }
                case 'Q': { double a1 = ox + n(tk, i++), b1 = oy + n(tk, i++); x = ox + n(tk, i++); y = oy + n(tk, i++); p.quadTo(a1, b1, x, y); cx2 = a1; cy2 = b1; break; }
                case 'T': { double a1 = (prev == 'Q' || prev == 'T') ? 2 * x - cx2 : x, b1 = (prev == 'Q' || prev == 'T') ? 2 * y - cy2 : y; x = ox + n(tk, i++); y = oy + n(tk, i++); p.quadTo(a1, b1, x, y); cx2 = a1; cy2 = b1; break; }
                case 'A': { double rx = n(tk, i++), ry = n(tk, i++), phi = n(tk, i++); boolean la = n(tk, i++) != 0, sw = n(tk, i++) != 0; double nx = ox + n(tk, i++), ny = oy + n(tk, i++);
                    arco(p, x, y, rx, ry, phi, la, sw, nx, ny); x = nx; y = ny; break; }
                default: i++;
            }
            prev = C;
        }
        return p;
    }

    private static double n(List<Object> tk, int i) { return (Double) tk.get(i); }

    private static void arco(Path2D p, double x0, double y0, double rx, double ry, double phiDeg, boolean large, boolean sweep, double x, double y) {
        if (rx == 0 || ry == 0) { p.lineTo(x, y); return; }
        double phi = Math.toRadians(phiDeg), cos = Math.cos(phi), sin = Math.sin(phi);
        double dx2 = (x0 - x) / 2, dy2 = (y0 - y) / 2;
        double x1p = cos * dx2 + sin * dy2, y1p = -sin * dx2 + cos * dy2;
        rx = Math.abs(rx); ry = Math.abs(ry);
        double lam = x1p * x1p / (rx * rx) + y1p * y1p / (ry * ry);
        if (lam > 1) { double s = Math.sqrt(lam); rx *= s; ry *= s; }
        double num = rx * rx * ry * ry - rx * rx * y1p * y1p - ry * ry * x1p * x1p;
        double den = rx * rx * y1p * y1p + ry * ry * x1p * x1p;
        double coef = (large == sweep ? -1 : 1) * Math.sqrt(Math.max(0, num / den));
        double cxp = coef * (rx * y1p / ry), cyp = coef * -(ry * x1p / rx);
        double cx = cos * cxp - sin * cyp + (x0 + x) / 2, cy = sin * cxp + cos * cyp + (y0 + y) / 2;
        double ux = (x1p - cxp) / rx, uy = (y1p - cyp) / ry, vx = (-x1p - cxp) / rx, vy = (-y1p - cyp) / ry;
        double t1 = Math.atan2(uy, ux);
        double dt = Math.atan2(ux * vy - uy * vx, ux * vx + uy * vy);
        if (!sweep && dt > 0) dt -= 2 * Math.PI; else if (sweep && dt < 0) dt += 2 * Math.PI;
        int segs = (int) Math.ceil(Math.abs(dt) / (Math.PI / 2));
        double delta = dt / segs, k = 4.0 / 3.0 * Math.tan(delta / 4);
        double t = t1;
        for (int s = 0; s < segs; s++) {
            double c1 = Math.cos(t), s1 = Math.sin(t), c2 = Math.cos(t + delta), s2 = Math.sin(t + delta);
            double[] q1 = {c1 - k * s1, s1 + k * c1}, q2 = {c2 + k * s2, s2 - k * c2}, q3 = {c2, s2};
            double[][] pts = {q1, q2, q3}; double[] o = new double[6];
            for (int j = 0; j < 3; j++) {
                double px = pts[j][0] * rx, py = pts[j][1] * ry;
                o[j * 2] = cos * px - sin * py + cx; o[j * 2 + 1] = sin * px + cos * py + cy;
            }
            p.curveTo(o[0], o[1], o[2], o[3], o[4], o[5]);
            t += delta;
        }
    }

  
    public static void dibujar(Graphics2D g0, String markup, double[] vb, double x, double y, double w, double h, Color colorActual, float grosor) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        double esc = Math.min(w / vb[2], h / vb[3]);
        g.translate(x + (w - vb[2] * esc) / 2, y + (h - vb[3] * esc) / 2);
        g.scale(esc, esc);
        g.translate(-vb[0], -vb[1]);
        for (Elemento e : parsear(markup)) {
            Composite prev = g.getComposite();
            if (e.opacidad < 1f) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, e.opacidad));
            if (e.usaColorActual) {
                g.setColor(colorActual);
                g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(e.forma);
            } else {
                if (e.relleno != null) { g.setColor(e.relleno); g.fill(e.forma); }
                if (e.trazo != null) {
                    g.setColor(e.trazo);
                    g.setStroke(new BasicStroke(e.grosor > 0 ? e.grosor : 1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(e.forma);
                }
            }
            g.setComposite(prev);
        }
        g.dispose();
    }
}
