package vista.dialogos;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterJob;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.DetalleVenta;
import repository.AlmacenDatos.ComprobanteRegistro;
import util.PdfImagenes;
import vista.componentes.Formato;
import vista.componentes.Ui;
import vista.marco.Navegador;
import vista.tema.*;


public final class Impresion {
    private Impresion() {}

    private static final double ESCALA = 3.0;   


    public static Path elegirDestino(String nombre, String extension, String descripcion) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Guardar " + descripcion);
        fc.setFileFilter(new FileNameExtensionFilter(descripcion + " (*." + extension + ")", extension));
        fc.setSelectedFile(new File(nombre.replaceAll("[\\\\/:*?\"<>|]", "_") + "." + extension));
        if (fc.showSaveDialog(Navegador.marco()) != JFileChooser.APPROVE_OPTION) return null;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith("." + extension)) f = new File(f.getParentFile(), f.getName() + "." + extension);
        if (f.exists() && JOptionPane.showConfirmDialog(Navegador.marco(), f.getName() + " ya existe. ¿Reemplazarlo?", "Guardar",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return null;
        return f.toPath();
    }


    public static void guardado(String titulo, Path p) {
        Navegador.aviso(titulo, p.getFileName() + " · " + (p.getParent() == null ? "" : p.getParent().toString()), Navegador.TipoAviso.EXITO);
        try { if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) Desktop.getDesktop().open(p.toFile()); }
        catch (Exception ignored) { }
    }


    public static void guardar(String tituloOk, Path destino, ModalBase.Accion escribir) {
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception { escribir.ejecutar(); return null; }
            @Override protected void done() {
                try { get(); guardado(tituloOk, destino); }
                catch (Exception e) {
                    Throwable c = e.getCause() == null ? e : e.getCause();
                    Navegador.aviso("No se pudo guardar", c.getMessage() == null ? c.toString() : c.getMessage(), Navegador.TipoAviso.ERROR);
                }
            }
        }.execute();
    }



    public static List<PdfImagenes.Pagina> paginasComprobante(ComprobanteRegistro c) {
        DocumentoDialogo.PaginaPdf p = new DocumentoDialogo.PaginaPdf(c);
        int w = DocumentoDialogo.PaginaPdf.W, h = p.H;
        BufferedImage img = lienzo(w, h, ESCALA);
        Graphics2D g = preparar(img, ESCALA);
        p.pintar(g);
        g.dispose();
        return List.of(new PdfImagenes.Pagina(img, w, h));
    }

    public static void imprimirComprobante(ComprobanteRegistro c) {
        DocumentoDialogo.PaginaPdf p = new DocumentoDialogo.PaginaPdf(c);
        imprimir(c.numero(), 1, (g, i) -> p.pintar(g), DocumentoDialogo.PaginaPdf.W, p.H);
    }



    private static final int PW = 612, PH = 792, M = 40;  
    
    public static List<PdfImagenes.Pagina> reporte(String titulo, String subtitulo, List<ComprobanteRegistro> lista, boolean detalle) {
        List<List<Object[]>> paginas = paginar(lista, detalle);
        List<PdfImagenes.Pagina> l = new ArrayList<>();
        double sub = 0, itb = 0, tot = 0;
        for (ComprobanteRegistro c : lista) { if (c.esCierre()) continue; double s = c.esNotaCredito() ? -1 : 1; sub += s * c.subtotal(); itb += s * c.itbis(); tot += c.totalConSigno(); }
        double[] totales = {sub, itb, tot};
        for (int i = 0; i < paginas.size(); i++) {
            BufferedImage img = lienzo(PW, PH, 2.2);
            Graphics2D g = preparar(img, 2.2);
            pintarReporte(g, titulo, subtitulo, paginas.get(i), i + 1, paginas.size(), i == paginas.size() - 1 ? totales : null, lista.size());
            g.dispose();
            l.add(new PdfImagenes.Pagina(img, PW, PH));
        }
        return l;
    }


    private static List<List<Object[]>> paginar(List<ComprobanteRegistro> lista, boolean detalle) {
        List<Object[]> filas = new ArrayList<>();
        for (ComprobanteRegistro c : lista) {
            filas.add(new Object[]{c});
            if (detalle) for (DetalleVenta d : c.detalles()) filas.add(new Object[]{d, c});
        }
        List<List<Object[]>> pags = new ArrayList<>();
        int porPagina = 34;
        for (int i = 0; i < filas.size(); i += porPagina) pags.add(filas.subList(i, Math.min(filas.size(), i + porPagina)));
        if (pags.isEmpty()) pags.add(List.of());
        return pags;
    }

    private static void pintarReporte(Graphics2D g, String titulo, String subtitulo, List<Object[]> filas, int pag, int de, double[] totales, int cantidad) {
        g.setColor(Color.WHITE); g.fillRect(0, 0, PW, PH);
        SvgMini.dibujar(g, Ilustraciones.LOGO, Ilustraciones.LOGO_VB, M, M - 4, 22, 22, null, 1);
        txt(g, Service.XmlECF.empresa("nombre", "Kiosko POS"), M + 30, M + 6, Tipografia.bold(11f), Paleta.CARBON);
        txt(g, "RNC " + Formato.rnc(Service.XmlECF.empresa("rnc", "")), M + 30, M + 18, Tipografia.regular(7.5f), Paleta.TEXTO_SUAVE);
        der(g, titulo, PW - M, M + 6, Tipografia.bold(12f), Paleta.AZUL_MARINO);
        der(g, subtitulo, PW - M, M + 18, Tipografia.regular(8f), Paleta.TEXTO_SUAVE);
        g.setColor(Paleta.LINEA); g.fill(new Rectangle2D.Double(M, M + 30, PW - 2 * M, 1));
        int ty = M + 42;
        g.setColor(Paleta.AZUL_MARINO); g.fill(new Rectangle2D.Double(M, ty, PW - 2 * M, 18));
        int[] cx = {M + 6, M + 88, M + 116, M + 172};
        int xSub = PW - M - 150, xItb = PW - M - 80, xTot = PW - M - 6;
        String[] h = {"Número", "Tipo", "Fecha", "Cliente"};
        for (int i = 0; i < h.length; i++) txt(g, h[i], cx[i], ty + 12, Tipografia.semibold(7.5f), Color.WHITE);
        der(g, "Subtotal", xSub, ty + 12, Tipografia.semibold(7.5f), Color.WHITE);
        der(g, "ITBIS", xItb, ty + 12, Tipografia.semibold(7.5f), Color.WHITE);
        der(g, "Total", xTot, ty + 12, Tipografia.semibold(7.5f), Color.WHITE);
        int y = ty + 32;
        if (filas.isEmpty()) txt(g, "No hay comprobantes en el período.", cx[0], y, Tipografia.regular(8f), Paleta.TEXTO_SUAVE);
        for (Object[] f : filas) {
            if (f[0] instanceof ComprobanteRegistro c) {
                double s = c.esNotaCredito() ? -1 : 1;
                txt(g, recortar(c.numero(), 18), cx[0], y, Tipografia.semibold(7.5f), Paleta.CARBON);
                txt(g, c.esCierre() ? "Cierre" : c.esNotaCredito() ? "34" : String.valueOf(c.tipoEcf()), cx[1], y, Tipografia.regular(7.5f), Paleta.CARBON);
                txt(g, Formato.fecha(c.fecha()), cx[2], y, Tipografia.regular(7.5f), Paleta.CARBON);
                txt(g, recortar(c.esCierre() ? "Cierre del día" : c.clienteNombre(), 22) + "  ·  " + c.estado().name().charAt(0) + c.estado().name().substring(1).toLowerCase(), cx[3], y, Tipografia.regular(7.5f), Paleta.CARBON);
                der(g, Formato.monto(s * c.subtotal()), xSub, y, Tipografia.regular(7.5f), Paleta.CARBON);
                der(g, Formato.monto(s * c.itbis()), xItb, y, Tipografia.regular(7.5f), Paleta.CARBON);
                der(g, Formato.monto(c.totalConSigno()), xTot, y, Tipografia.semibold(7.5f), Paleta.CARBON);
                g.setColor(Paleta.LINEA); g.draw(new Line2D.Double(M, y + 6, PW - M, y + 6));
            } else if (f[0] instanceof DetalleVenta d) {
                txt(g, d.getCantidad() + " × " + recortar(d.getProducto().getNombre(), 40) + "  (" + d.getProducto().getCodigo() + ")", cx[1], y, Tipografia.regular(7f), Paleta.TEXTO_SUAVE);
                der(g, Formato.monto(d.getProducto().getPrecioVenta()) + " c/u", xSub, y, Tipografia.regular(7f), Paleta.TEXTO_SUAVE);
                der(g, Formato.monto(d.getSubtotal()), xTot, y, Tipografia.regular(7f), Paleta.TEXTO_SUAVE);
            }
            y += 18;
        }
        if (totales != null) {
            y += 6;
            g.setColor(Paleta.CARBON); g.fill(new Rectangle2D.Double(xSub - 90, y - 10, PW - M - xSub + 90, 0.8));
            txt(g, cantidad + (cantidad == 1 ? " comprobante" : " comprobantes") + " · Total neto", xSub - 230, y + 4, Tipografia.semibold(8f), Paleta.CARBON);
            der(g, Formato.monto(totales[0]), xSub, y + 4, Tipografia.semibold(8f), Paleta.CARBON);
            der(g, Formato.monto(totales[1]), xItb, y + 4, Tipografia.semibold(8f), Paleta.CARBON);
            der(g, Formato.rd(totales[2]), xTot, y + 4, Tipografia.bold(9f), Paleta.CARBON);
        }
        g.setColor(Paleta.LINEA); g.fill(new Rectangle2D.Double(M, PH - M - 8, PW - 2 * M, 1));
        txt(g, "Generado por Kiosko POS · " + Formato.fecha(LocalDate.now()), M, PH - M + 6, Tipografia.regular(7f), Paleta.TEXTO_TENUE);
        der(g, "Página " + pag + " de " + de, PW - M, PH - M + 6, Tipografia.regular(7f), Paleta.TEXTO_TENUE);
    }

 
    interface Pintor { void pintar(Graphics2D g, int pagina); }


    static void imprimir(String nombre, int paginas, Pintor pintor, double ancho, double alto) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName(nombre);
        job.setPrintable((Graphics g, PageFormat pf, int i) -> {
            if (i >= paginas) return Printable.NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) g;
            g2.translate(pf.getImageableX(), pf.getImageableY());
            double s = Math.min(pf.getImageableWidth() / ancho, pf.getImageableHeight() / alto);
            g2.scale(s, s);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            pintor.pintar(g2, i);
            return Printable.PAGE_EXISTS;
        });
        if (!job.printDialog()) return;
        try { job.print(); Navegador.aviso("Enviado a la impresora", nombre, Navegador.TipoAviso.EXITO); }
        catch (Exception e) { Navegador.aviso("No se pudo imprimir", e.getMessage(), Navegador.TipoAviso.ERROR); }
    }

    public static void imprimirReporte(String titulo, String subtitulo, List<ComprobanteRegistro> lista, boolean detalle) {
        List<PdfImagenes.Pagina> ps = reporte(titulo, subtitulo, lista, detalle);
        imprimir(titulo, ps.size(), (g, i) -> g.drawImage(ps.get(i).imagen(), 0, 0, PW, PH, null), PW, PH);
    }

    private static BufferedImage lienzo(int w, int h, double escala) {
        return new BufferedImage((int) Math.round(w * escala), (int) Math.round(h * escala), BufferedImage.TYPE_INT_RGB);
    }

    private static Graphics2D preparar(BufferedImage img, double escala) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.scale(escala, escala);
        return g;
    }

    private static String recortar(String s, int n) { return s == null ? "" : s.length() > n ? s.substring(0, n - 1) + "…" : s; }
    private static void txt(Graphics2D g, String s, double x, double y, Font f, Color c) { g.setFont(f); g.setColor(c); g.drawString(s == null ? "" : s, (float) x, (float) y); }
    private static void der(Graphics2D g, String s, double x, double y, Font f, Color c) { g.setFont(f); g.setColor(c); g.drawString(s, (float) (x - g.getFontMetrics().stringWidth(s)), (float) y); }

}
