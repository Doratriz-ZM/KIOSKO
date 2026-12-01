package vista.dialogos;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.geom.Line2D;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import model.DetalleVenta;
import repository.AlmacenDatos.ComprobanteRegistro;
import vista.componentes.*;
import vista.marco.Navegador;
import vista.paginas.AjustesPagina;
import vista.tema.*;

public class DocumentoDialogo extends Tarjeta {

    private final ComprobanteRegistro c;
    private final String xml;
    private final CardLayout cartas = new CardLayout();
    private final JPanel cuerpo = new JPanel(cartas);
    private final CardLayout cartasPie = new CardLayout();
    private final JPanel pie = new JPanel(cartasPie);
    private final JLabel titulo = Ui.texto("", Tipografia.semibold(18f), Paleta.CARBON);
    private final JLabel subtitulo = Ui.ayuda("");
    private final JPanel iconoCab = Ui.transparente(new BorderLayout());
    private PaginaPdf pagina;

    public DocumentoDialogo(ComprobanteRegistro comprobante, int pestana) {
        super(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[][grow,fill][]"), 16, 18, 0.30f, 10);
        this.c = comprobante;
        this.xml = generarXml(comprobante);
        recortar();

        JPanel cab = new JPanel(new MigLayout("insets 22 28 18 24, gap 0, fillx", "[]14[grow][]16[]", "[][]")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Paleta.LINEA); g.fillRect(0, getHeight() - 1, getWidth(), 1); }
        };
        cab.setOpaque(false);
        cab.add(iconoCab, "spany 2");
        cab.add(titulo);
        Segmentado seg = new Segmentado(pestana, "XML", "PDF");
        seg.alCambiar(this::mostrar);
        cab.add(seg, "spany 2, w 180!, h 44!");
        Boton cerrar = Boton.icono("cerrar", Boton.Tipo.SUAVE, 36, "Cerrar");
        cerrar.addActionListener(e -> Navegador.cerrar());
        cab.add(cerrar, "spany 2, wrap");
        cab.add(subtitulo, "gaptop 4");
        add(cab);

        cuerpo.add(visorXml(), "xml");
        cuerpo.add(visorPdf(), "pdf");
        add(cuerpo, "grow");

        pie.setOpaque(false);
        pie.add(pieXml(), "xml");
        pie.add(piePdf(), "pdf");
        add(pie);
        mostrar(pestana);
    }

    @Override public Dimension getPreferredSize() { return new Dimension(956, 740); }

    public void abrir() { Navegador.modal(this); }

    private void mostrar(int i) {
        boolean x = i == 0;
        cartas.show(cuerpo, x ? "xml" : "pdf");
        cartasPie.show(pie, x ? "xml" : "pdf");
        titulo.setText(c.numero() + (x ? ".xml" : ".pdf"));
        subtitulo.setText(x ? c.tipoTexto() + " · " + xml.split("\n").length + " líneas · vista previa" : "Representación impresa · " + Formato.fecha(c.fecha()));
        iconoCab.removeAll();
        iconoCab.add(Graficos.iconoEnRecuadro(x ? "codigo" : "archivo", 44, 22, x ? Paleta.ACERO_SUAVE : Paleta.ERR_FONDO, x ? Paleta.AZUL_ACERO : Paleta.ERR_TEXTO, 10));
        iconoCab.revalidate(); iconoCab.repaint();
    }



    private static String esc(String s) { return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }
    private static String fechaXml(java.time.LocalDate d) { return d == null ? "" : String.format("%02d-%02d-%d", d.getDayOfMonth(), d.getMonthValue(), d.getYear()); }

  
    static String generarXml(ComprobanteRegistro c) {
        StringBuilder x = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<ECF>\n  <Encabezado>\n    <Version>1.0</Version>\n    <IdDoc>\n");
        x.append("      <TipoeCF>").append(c.esNotaCredito() ? "34" : esc(c.tipoEcf())).append("</TipoeCF>\n");
        x.append("      <eNCF>").append(esc(c.encf())).append("</eNCF>\n");
        x.append("    </IdDoc>\n    <Emisor>\n");
        x.append("      <RNCEmisor>").append(esc(AjustesPagina.empresa("rnc", ""))).append("</RNCEmisor>\n");
        x.append("      <RazonSocialEmisor>").append(esc(AjustesPagina.empresa("nombre", ""))).append("</RazonSocialEmisor>\n");
        x.append("      <FechaEmision>").append(fechaXml(c.fecha())).append("</FechaEmision>\n    </Emisor>\n");
        if (c.cliente() != null) {
            x.append("    <Comprador>\n");
            if (c.clienteRnc() != null) x.append("      <RNCComprador>").append(esc(c.clienteRnc())).append("</RNCComprador>\n");
            x.append("      <RazonSocialComprador>").append(esc(c.clienteNombre())).append("</RazonSocialComprador>\n    </Comprador>\n");
        }
        x.append("    <Totales>\n");
        x.append("      <MontoGravadoTotal>").append(String.format(java.util.Locale.US, "%.2f", c.subtotal())).append("</MontoGravadoTotal>\n");
        x.append("      <TotalITBIS>").append(String.format(java.util.Locale.US, "%.2f", c.itbis())).append("</TotalITBIS>\n");
        x.append("      <MontoTotal>").append(String.format(java.util.Locale.US, "%.2f", c.total())).append("</MontoTotal>\n");
        x.append("    </Totales>\n  </Encabezado>\n");
        if (c.esNotaCredito()) {
            x.append("  <InformacionReferencia>\n      <NCFModificado>").append(esc(c.encfOrigen())).append("</NCFModificado>\n");
            x.append("      <RazonModificacion>").append(esc(c.motivo())).append("</RazonModificacion>\n  </InformacionReferencia>\n");
        }
        if (!c.detalles().isEmpty()) {
            x.append("  <DetallesItems>\n");
            int n = 1;
            for (DetalleVenta d : c.detalles()) {
                x.append("    <Item>\n      <NumeroLinea>").append(n++).append("</NumeroLinea>\n");
                x.append("      <NombreItem>").append(esc(d.getProducto().getNombre())).append("</NombreItem>\n");
                x.append("      <CantidadItem>").append(d.getCantidad()).append("</CantidadItem>\n");
                x.append("      <PrecioUnitarioItem>").append(String.format(java.util.Locale.US, "%.2f", d.getProducto().getPrecioVenta())).append("</PrecioUnitarioItem>\n");
                x.append("      <MontoItem>").append(String.format(java.util.Locale.US, "%.2f", d.getSubtotal())).append("</MontoItem>\n    </Item>\n");
            }
            x.append("  </DetallesItems>\n");
        }
        return x.append("</ECF>").toString();
    }

    private JComponent visorXml() {
        JPanel env = new JPanel(new MigLayout("insets 16 24 16 24, fill"));
        env.setBackground(Color.WHITE);
        String[] lineas = xml.split("\n");
        JComponent codigo = new JComponent() {
            final Font fu = Tipografia.mono(12.5f);
            { setPreferredSize(new Dimension(840, lineas.length * 19 + 28)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Paleta.AZUL_MARINO); g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(0x0B1622)); g2.fillRect(0, 0, 52, getHeight());
                Pattern tag = Pattern.compile("</?[A-Za-z0-9]+>"); Pattern val = Pattern.compile(">([^<]+)<");
                for (int i = 0; i < lineas.length; i++) {
                    int y = 14 + i * 19 + 13;
                    g2.setFont(Tipografia.regular(12f)); g2.setColor(new Color(0x5C7088));
                    String n = String.valueOf(i + 1); FontMetrics fn = g2.getFontMetrics();
                    g2.drawString(n, 40 - fn.stringWidth(n), y);
                    g2.setFont(fu); FontMetrics fm = g2.getFontMetrics();
                    String ln = lineas[i];
                    if (i == 0) { g2.setColor(new Color(0x7D8FA3)); g2.drawString(ln, 68, y); continue; }
                    Color[] col = new Color[ln.length()];
                    java.util.Arrays.fill(col, new Color(0xE6EDF3));
                    Matcher m = tag.matcher(ln); while (m.find()) for (int k = m.start(); k < m.end(); k++) col[k] = new Color(0x86B4E6);
                    Matcher v = val.matcher(ln); if (v.find()) for (int k = v.start(1); k < v.end(1); k++) col[k] = new Color(0x9FDDB8);
                    int x = 68;
                    for (int k = 0; k < ln.length(); k++) { g2.setColor(col[k]); String ch = String.valueOf(ln.charAt(k)); g2.drawString(ch, x, y); x += fm.stringWidth(ch); }
                }
                g2.dispose();
            }
        };
        JScrollPane sp = new JScrollPane(codigo);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Paleta.AZUL_MARINO);
        sp.getVerticalScrollBar().setUnitIncrement(19);
        Tarjeta marco = new Tarjeta(new BorderLayout(), 10, 0, 0f, 0).fondo(Paleta.AZUL_MARINO).borde(null, 0).recortar();
        marco.add(sp);
        env.add(marco, "grow");
        return env;
    }

    private JComponent pieXml() {
        JPanel p = pieBase();
        p.add(new Insignia("Vista previa · sin firma digital", "info", Paleta.PROC_FONDO, Paleta.PROC_BORDE, Paleta.PROC_TEXTO, Tipografia.semibold(12f), 10, 5, 6));
        Boton copiar = new Boton("Copiar", "copiar", Boton.Tipo.CONTORNO);
        copiar.addActionListener(e -> {
            try { Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(xml), null); } catch (Exception ignored) { }
            Navegador.aviso("XML copiado", null, Navegador.TipoAviso.INFO);
        });
        Boton desc = new Boton("Descargar XML", "descargar", Boton.Tipo.PRIMARIO);
        desc.addActionListener(e -> guardar(c.numero() + ".xml", xml));
        p.add(copiar, "w 140!"); p.add(desc, "w 188!");
        return p;
    }


    private void guardar(String nombre, String contenido) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File(nombre));
        if (fc.showSaveDialog(Navegador.marco()) == JFileChooser.APPROVE_OPTION) {
            try {
                java.nio.file.Files.writeString(fc.getSelectedFile().toPath(), contenido, java.nio.charset.StandardCharsets.UTF_8);
                Navegador.aviso("XML guardado", fc.getSelectedFile().getName(), Navegador.TipoAviso.EXITO);
            } catch (java.io.IOException ex) { Navegador.aviso("No se pudo guardar", ex.getMessage(), Navegador.TipoAviso.ERROR); }
        }
    }



    private JComponent visorPdf() {
        JPanel visor = new JPanel(new MigLayout("insets 12 0 0 0, gap 0, wrap 1, fill", "[center]", "[][grow,fill]"));
        visor.setBackground(new Color(0xE4E9EE));
        Tarjeta barra = new Tarjeta(new MigLayout("insets 4 10 4 10, gap 8", "[][][]12[]12[]"), 8, 2, 0.10f, 1);
        JLabel zoom = Ui.texto("100 %", Tipografia.semibold(13f), Paleta.CARBON);
        pagina = new PaginaPdf(c);
        JButton menos = herramienta("zoomMenos", "Alejar"), mas = herramienta("zoomMas", "Acercar"), imp = herramienta("imprimir", "Imprimir");
        menos.addActionListener(e -> { pagina.zoom(-0.1); zoom.setText(Math.round(pagina.escala * 100) + " %"); });
        mas.addActionListener(e -> { pagina.zoom(0.1); zoom.setText(Math.round(pagina.escala * 100) + " %"); });
        imp.addActionListener(e -> Navegador.aviso("Pendiente de conectar", "La impresión corresponde a la capa de servicios.", Navegador.TipoAviso.INFO));
        barra.add(menos); barra.add(zoom); barra.add(mas);
        barra.add(Ui.texto("Página 1 de 1", Tipografia.semibold(13f), Paleta.CARBON));
        barra.add(imp);
        visor.add(barra, "gapbottom 10");
        JPanel lienzo = new JPanel(new MigLayout("insets 0 0 24 0, align center top"));
        lienzo.setOpaque(false);
        lienzo.add(pagina);
        JScrollPane sp = new JScrollPane(lienzo);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false); sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        visor.add(sp, "grow");
        return visor;
    }

    private static JButton herramienta(String icono, String texto) {
        JButton b = new JButton(Iconos.de(icono, 20, Paleta.AZUL_PETROLEO));
        b.putClientProperty("JButton.buttonType", "toolBarButton");
        b.setToolTipText(texto);
        return b;
    }

    private JComponent piePdf() {
        JPanel p = pieBase();
        Boton correo = new Boton("Enviar por correo", "correo", Boton.Tipo.CONTORNO);
        correo.addActionListener(e -> Navegador.aviso("Pendiente de conectar", "El envío por correo corresponde a la capa de servicios.", Navegador.TipoAviso.INFO));
        p.add(correo);
        Boton imp = new Boton("Imprimir", "imprimir", Boton.Tipo.CONTORNO);
        imp.addActionListener(e -> Navegador.aviso("Pendiente de conectar", "La impresión corresponde a la capa de servicios.", Navegador.TipoAviso.INFO));
        Boton desc = new Boton("Descargar PDF", "descargar", Boton.Tipo.PRIMARIO);
        desc.addActionListener(e -> Navegador.aviso("Pendiente de conectar", "Generar el PDF corresponde a la capa de servicios.", Navegador.TipoAviso.INFO));
        p.add(imp, "w 140!"); p.add(desc, "w 188!");
        return p;
    }

    private JPanel pieBase() {
        return new JPanel(new MigLayout("insets 16 24 18 24, gap 12, fillx", "[]push[][]")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Color.WHITE); g.fillRect(0, 0, getWidth(), getHeight()); g.setColor(Paleta.LINEA); g.fillRect(0, 0, getWidth(), 1); }
        };
    }

    
    static final class PaginaPdf extends JComponent {
        static final int W = 440;
        final ComprobanteRegistro c; final int H;
        double escala = 1.0;
        PaginaPdf(ComprobanteRegistro c) {
            this.c = c;
            H = Math.max(570, 420 + c.detalles().size() * 22);
            setPreferredSize(new Dimension(W + 24, H + 24));
        }
        void zoom(double d) { escala = Math.max(0.6, Math.min(1.6, escala + d)); setPreferredSize(new Dimension((int) (W * escala) + 24, (int) (H * escala) + 24)); revalidate(); repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            g2.translate(12, 4);
            g2.scale(escala, escala);
            Ui.sombra(g2, 0, 0, W, H, 2, 8, 0.18f, 4);
            g2.setColor(Color.WHITE); g2.fillRect(0, 0, W, H);
            int m = 28;
            SvgMini.dibujar(g2, Ilustraciones.LOGO, Ilustraciones.LOGO_VB, m, m, 24, 24, null, 1);
            txt(g2, AjustesPagina.empresa("nombre", "Mi negocio"), m + 32, m + 10, Tipografia.bold(12f), Paleta.CARBON);
            txt(g2, "RNC " + Formato.rnc(AjustesPagina.empresa("rnc", "")), m + 32, m + 24, Tipografia.regular(8f), Paleta.TEXTO_SUAVE);
            txt(g2, AjustesPagina.empresa("direccion", "") + "  " + AjustesPagina.empresa("telefono", ""), m, m + 42, Tipografia.regular(7.5f), Paleta.TEXTO_SUAVE);
            der(g2, c.tipoTexto() + " Electrónica", W - m, m + 10, Tipografia.bold(9.5f), Paleta.AZUL_MARINO);
            der(g2, "e-NCF: " + c.encf(), W - m, m + 30, Tipografia.semibold(9f), Paleta.CARBON);
            der(g2, "Fecha de emisión: " + Formato.fecha(c.fecha()), W - m, m + 42, Tipografia.regular(7.5f), Paleta.TEXTO_SUAVE);
            der(g2, "Estado DGII: " + c.estado().name().toLowerCase(), W - m, m + 52, Tipografia.regular(7.5f), Paleta.TEXTO_SUAVE);
            g2.setColor(Paleta.LINEA); g2.fill(new java.awt.geom.Rectangle2D.Double(m, 92, W - 2 * m, 1));
            Ui.rellenarRedondeado(g2, Paleta.GRIS_CLARO, m, 102, W - 2 * m, 42, 4);
            txt(g2, "COMPRADOR", m + 10, 117, Tipografia.semibold(7f), Paleta.TEXTO_SUAVE);
            txt(g2, c.clienteNombre() + (c.clienteRnc() != null ? " · RNC " + Formato.rnc(c.clienteRnc()) : ""), m + 10, 132, Tipografia.semibold(8.5f), Paleta.CARBON);
            if (c.esNotaCredito()) {
                txt(g2, "MODIFICA", W - m - 120, 117, Tipografia.semibold(7f), Paleta.TEXTO_SUAVE);
                txt(g2, c.encfOrigen() == null ? "—" : c.encfOrigen(), W - m - 120, 132, Tipografia.semibold(8.5f), Paleta.CARBON);
            }
            int ty = 156;
            Ui.rellenarRedondeado(g2, Paleta.AZUL_MARINO, m, ty, W - 2 * m, 20, 2);
            int[] cx = {m + 8, m + 186, m + 228, m + 276, m + 330};
            String[] h = {"Descripción", "Cant.", "Precio", "ITBIS", "Importe"};
            for (int i = 0; i < h.length; i++) txt(g2, h[i], cx[i], ty + 13, Tipografia.semibold(7.5f), Color.WHITE);
            List<DetalleVenta> ls = c.detalles();
            int y = ty + 38;
            if (ls.isEmpty()) { txt(g2, c.esNotaCredito() ? "Motivo: " + (c.motivo() == null ? "—" : c.motivo()) : "Sin líneas", cx[0], y, Tipografia.regular(8f), Paleta.TEXTO_SUAVE); y += 22; }
            for (DetalleVenta d : ls) {
                String nombre = d.getProducto().getNombre(); if (nombre.length() > 34) nombre = nombre.substring(0, 34) + "…";
                String[] col = {nombre, String.valueOf(d.getCantidad()), Formato.monto(d.getProducto().getPrecioVenta()), Formato.monto(d.getITBIS()), Formato.monto(d.getSubtotal())};
                for (int i = 0; i < 5; i++) txt(g2, col[i], cx[i], y, i == 4 ? Tipografia.semibold(8f) : Tipografia.regular(8f), Paleta.CARBON);
                g2.setColor(Paleta.LINEA); g2.draw(new Line2D.Double(m, y + 8, W - m, y + 8));
                y += 22;
            }
            int tx = W - m - 170, yy = y + 14;
            txt(g2, "Subtotal", tx, yy, Tipografia.regular(8f), Paleta.TEXTO_SUAVE); der(g2, Formato.rd(c.subtotal()), W - m, yy, Tipografia.semibold(8f), Paleta.CARBON);
            txt(g2, "ITBIS", tx, yy + 15, Tipografia.regular(8f), Paleta.TEXTO_SUAVE); der(g2, Formato.rd(c.itbis()), W - m, yy + 15, Tipografia.semibold(8f), Paleta.CARBON);
            g2.setColor(Paleta.CARBON); g2.fill(new java.awt.geom.Rectangle2D.Double(tx, yy + 23, 170, 0.8));
            txt(g2, "TOTAL", tx, yy + 40, Tipografia.bold(10f), Paleta.CARBON); der(g2, Formato.rd(c.total()), W - m, yy + 40, Tipografia.bold(11f), Paleta.CARBON);
            int qy = yy + 64;
            qr(g2, m, qy, 80, c.id());
            txt(g2, "Código QR y firma: se generan al emitir con el certificado", m + 94, qy + 12, Tipografia.regular(7.5f), Paleta.TEXTO_SUAVE);
            txt(g2, "Consulta en dgii.gov.do", m + 94, qy + 26, Tipografia.regular(7.5f), Paleta.AZUL_ACERO);
            g2.setColor(Paleta.LINEA); g2.fill(new java.awt.geom.Rectangle2D.Double(m, qy + 100, W - 2 * m, 1));
            txt(g2, "Representación impresa de un comprobante fiscal electrónico.", m, qy + 116, Tipografia.regular(7f), Paleta.TEXTO_TENUE);
            g2.dispose();
        }

        private static void txt(Graphics2D g, String s, double x, double y, Font f, Color c) { g.setFont(f); g.setColor(c); g.drawString(s, (float) x, (float) y); }
        private static void der(Graphics2D g, String s, double x, double y, Font f, Color c) { g.setFont(f); g.setColor(c); g.drawString(s, (float) (x - g.getFontMetrics().stringWidth(s)), (float) y); }


        private static void qr(Graphics2D g, int x, int y, int tam, int semilla) {
            int n = 25; double cs = tam / (double) n;
            Random r = new Random(semilla);
            g.setColor(new Color(0xC9D2DB));
            for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
                boolean fin = (i < 8 && j < 8) || (i > 16 && j < 8) || (i < 8 && j > 16);
                if (!fin && r.nextDouble() > 0.52) g.fill(new java.awt.geom.Rectangle2D.Double(x + i * cs, y + j * cs, cs + 0.2, cs + 0.2));
            }
            int[][] f = {{0, 0}, {18, 0}, {0, 18}};
            for (int[] p : f) {
                g.setColor(new Color(0xC9D2DB)); g.fill(new java.awt.geom.Rectangle2D.Double(x + p[0] * cs, y + p[1] * cs, 7 * cs, 7 * cs));
                g.setColor(Color.WHITE); g.fill(new java.awt.geom.Rectangle2D.Double(x + (p[0] + 1) * cs, y + (p[1] + 1) * cs, 5 * cs, 5 * cs));
                g.setColor(new Color(0xC9D2DB)); g.fill(new java.awt.geom.Rectangle2D.Double(x + (p[0] + 2) * cs, y + (p[1] + 2) * cs, 3 * cs, 3 * cs));
            }
        }
    }
}
