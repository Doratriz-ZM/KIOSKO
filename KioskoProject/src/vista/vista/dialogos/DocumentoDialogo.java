package vista.dialogos;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.geom.Line2D;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import kiosko.vista.componentes.*;
import kiosko.vista.datos.DatosDemo;
import kiosko.vista.marco.Navegador;
import kiosko.vista.tema.*;

public class DocumentoDialogo extends Tarjeta {

    private final String encf;
    private final CardLayout cartas = new CardLayout();
    private final JPanel cuerpo = new JPanel(cartas);
    private final CardLayout cartasPie = new CardLayout();
    private final JPanel pie = new JPanel(cartasPie);
    private final JLabel titulo = Ui.texto("", Tipografia.semibold(18f), Paleta.CARBON);
    private final JLabel subtitulo = Ui.ayuda("");
    private final JPanel iconoCab = Ui.transparente(new BorderLayout());
    private PaginaPdf pagina;

    public DocumentoDialogo(String encf, int pestana) {
        super(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[][grow,fill][]"), 16, 18, 0.30f, 10);
        this.encf = encf;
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
        boolean xml = i == 0;
        cartas.show(cuerpo, xml ? "xml" : "pdf");
        cartasPie.show(pie, xml ? "xml" : "pdf");
        titulo.setText(encf + (xml ? ".xml" : ".pdf"));
        subtitulo.setText(xml ? "6.2 KB · Factura de Crédito Fiscal · firmado digitalmente" : "48 KB · Representación impresa · 1 página");
        iconoCab.removeAll();
        iconoCab.add(Graficos.iconoEnRecuadro(xml ? "codigo" : "archivo", 44, 22, xml ? Paleta.ACERO_SUAVE : Paleta.ERR_FONDO, xml ? Paleta.AZUL_ACERO : Paleta.ERR_TEXTO, 10));
        iconoCab.revalidate(); iconoCab.repaint();
    }

    static final String XML = String.join("\n",
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>", "<ECF>", "  <Encabezado>", "    <Version>1.0</Version>", "    <IdDoc>",
        "      <TipoeCF>31</TipoeCF>", "      <eNCF>E310000000318</eNCF>", "      <FechaVencimientoSecuencia>31-12-2027</FechaVencimientoSecuencia>",
        "      <TipoPago>1</TipoPago>", "    </IdDoc>", "    <Emisor>", "      <RNCEmisor>132004517</RNCEmisor>",
        "      <RazonSocialEmisor>Kiosko RD SRL</RazonSocialEmisor>", "      <FechaEmision>25-11-2026</FechaEmision>", "    </Emisor>",
        "    <Comprador>", "      <RNCComprador>131245678</RNCComprador>", "      <RazonSocialComprador>Colmado La Esquina SRL</RazonSocialComprador>",
        "    </Comprador>", "    <Totales>", "      <MontoGravadoTotal>2620.00</MontoGravadoTotal>", "      <ITBIS1>18</ITBIS1>",
        "      <TotalITBIS>471.60</TotalITBIS>", "      <MontoTotal>3091.60</MontoTotal>", "    </Totales>", "  </Encabezado>",
        "  <DetallesItems>", "    <Item>", "      <NumeroLinea>1</NumeroLinea>", "      <NombreItem>Refresco Cola 20oz</NombreItem>",
        "      <CantidadItem>24</CantidadItem>", "      <PrecioUnitarioItem>75.00</PrecioUnitarioItem>", "      <MontoItem>1800.00</MontoItem>", "    </Item>",
        "    <Item>", "      <NumeroLinea>2</NumeroLinea>", "      <NombreItem>Papitas 45g</NombreItem>", "      <CantidadItem>12</CantidadItem>",
        "      <PrecioUnitarioItem>35.00</PrecioUnitarioItem>", "      <MontoItem>420.00</MontoItem>", "    </Item>", "    <Item>",
        "      <NumeroLinea>3</NumeroLinea>", "      <NombreItem>Galletas soda</NombreItem>", "      <CantidadItem>10</CantidadItem>",
        "      <PrecioUnitarioItem>40.00</PrecioUnitarioItem>", "      <MontoItem>400.00</MontoItem>", "    </Item>", "  </DetallesItems>",
        "  <FechaHoraFirma>25-11-2026 14:30:12</FechaHoraFirma>", "  <Signature>", "    <SignatureValue>k9Xr2…QpZ=</SignatureValue>", "  </Signature>", "</ECF>");

    private JComponent visorXml() {
        JPanel env = new JPanel(new MigLayout("insets 16 24 16 24, fill"));
        env.setBackground(Color.WHITE);
        String[] lineas = XML.split("\n");
        JComponent codigo = new JComponent() {
            final Font f = Tipografia.mono(12.5f);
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
                    g2.setFont(f); FontMetrics fm = g2.getFontMetrics();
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
        p.add(new Insignia("Firma digital válida", "escudo", Paleta.OK_FONDO, Paleta.OK_BORDE, Paleta.OK_TEXTO, Tipografia.semibold(12f), 10, 5, 6));
        Boton copiar = new Boton("Copiar", "copiar", Boton.Tipo.CONTORNO);
        copiar.addActionListener(e -> {
            try { Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(XML), null); } catch (Exception ignored) { }
            Navegador.aviso("XML copiado", null, Navegador.TipoAviso.INFO);
        });
        Boton desc = new Boton("Descargar XML", "descargar", Boton.Tipo.PRIMARIO);
        desc.addActionListener(e -> { Navegador.cerrar(); Navegador.aviso("XML descargado", encf + ".xml · guardado en Descargas", Navegador.TipoAviso.EXITO); });
        p.add(copiar, "w 140!"); p.add(desc, "w 188!");
        return p;
    }


    private JComponent visorPdf() {
        JPanel visor = new JPanel(new MigLayout("insets 12 0 0 0, gap 0, wrap 1, fill", "[center]", "[][grow,fill]"));
        visor.setBackground(new Color(0xE4E9EE));
        Tarjeta barra = new Tarjeta(new MigLayout("insets 4 10 4 10, gap 8", "[][][]12[]12[]"), 8, 2, 0.10f, 1);
        JLabel zoom = Ui.texto("100 %", Tipografia.semibold(13f), Paleta.CARBON);
        pagina = new PaginaPdf();
        JButton menos = herramienta("zoomMenos", "Alejar"), mas = herramienta("zoomMas", "Acercar"), imp = herramienta("imprimir", "Imprimir");
        menos.addActionListener(e -> { pagina.zoom(-0.1); zoom.setText(Math.round(pagina.escala * 100) + " %"); });
        mas.addActionListener(e -> { pagina.zoom(0.1); zoom.setText(Math.round(pagina.escala * 100) + " %"); });
        imp.addActionListener(e -> Navegador.aviso("Enviado a la impresora", "HP LaserJet · Oficina", Navegador.TipoAviso.INFO));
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
        correo.addActionListener(e -> Navegador.aviso("PDF enviado", "compras@laesquina.do", Navegador.TipoAviso.EXITO));
        p.add(correo);
        Boton imp = new Boton("Imprimir", "imprimir", Boton.Tipo.CONTORNO);
        imp.addActionListener(e -> Navegador.aviso("Enviado a la impresora", null, Navegador.TipoAviso.INFO));
        Boton desc = new Boton("Descargar PDF", "descargar", Boton.Tipo.PRIMARIO);
        desc.addActionListener(e -> { Navegador.cerrar(); Navegador.aviso("PDF descargado", encf + ".pdf · guardado en Descargas", Navegador.TipoAviso.EXITO); });
        p.add(imp, "w 140!"); p.add(desc, "w 188!");
        return p;
    }

    private JPanel pieBase() {
        JPanel p = new JPanel(new MigLayout("insets 16 24 18 24, gap 12, fillx", "[]push[][]")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Color.WHITE); g.fillRect(0, 0, getWidth(), getHeight()); g.setColor(Paleta.LINEA); g.fillRect(0, 0, getWidth(), 1); }
        };
        return p;
    }

    /** Hoja tamaño carta con la representación impresa del e-CF. */
    static final class PaginaPdf extends JComponent {
        static final int W = 440, H = 570;
        double escala = 1.0;
        PaginaPdf() { setPreferredSize(new Dimension(W + 24, H + 24)); }
        void zoom(double d) { escala = Math.max(0.6, Math.min(1.6, escala + d)); setPreferredSize(new Dimension((int) (W * escala) + 24, (int) (H * escala) + 24)); revalidate(); repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            g2.translate(12, 4);
            g2.scale(escala, escala);
            Ui.sombra(g2, 0, 0, W, H, 2, 8, 0.18f, 4);
            g2.setColor(Color.WHITE); g2.fillRect(0, 0, W, H);
            int m = 28;
            SvgMini.dibujar(g2, Ilustraciones.LOGO, Ilustraciones.LOGO_VB, m, m, 24, 24, null, 1);
            txt(g2, "Kiosko RD SRL", m + 32, m + 10, Tipografia.bold(12f), Paleta.CARBON);
            txt(g2, "RNC 132-00451-7", m + 32, m + 24, Tipografia.regular(8f), Paleta.TEXTO_SUAVE);
            txt(g2, "Av. 27 de Febrero #120, Santo Domingo · 809-555-0100", m, m + 42, Tipografia.regular(7.5f), Paleta.TEXTO_SUAVE);
            der(g2, "Factura de Crédito Fiscal Electrónica", W - m, m + 10, Tipografia.bold(9.5f), Paleta.AZUL_MARINO);
            der(g2, "e-NCF: E310000000318", W - m, m + 30, Tipografia.semibold(9f), Paleta.CARBON);
            der(g2, "Fecha de emisión: 25/11/2026", W - m, m + 42, Tipografia.regular(7.5f), Paleta.TEXTO_SUAVE);
            der(g2, "Vencimiento secuencia: 31/12/2027", W - m, m + 52, Tipografia.regular(7.5f), Paleta.TEXTO_SUAVE);
            g2.setColor(Paleta.LINEA); g2.fill(new java.awt.geom.Rectangle2D.Double(m, 92, W - 2 * m, 1));
            Ui.rellenarRedondeado(g2, Paleta.GRIS_CLARO, m, 102, W - 2 * m, 42, 4);
            txt(g2, "COMPRADOR", m + 10, 117, Tipografia.semibold(7f), Paleta.TEXTO_SUAVE);
            txt(g2, "Colmado La Esquina SRL · RNC 131-24567-8", m + 10, 132, Tipografia.semibold(8.5f), Paleta.CARBON);
            txt(g2, "PAGO", W - m - 90, 117, Tipografia.semibold(7f), Paleta.TEXTO_SUAVE);
            txt(g2, "Contado", W - m - 90, 132, Tipografia.semibold(8.5f), Paleta.CARBON);
            int ty = 156;
            Ui.rellenarRedondeado(g2, Paleta.AZUL_MARINO, m, ty, W - 2 * m, 20, 2);
            int[] cx = {m + 8, m + 186, m + 228, m + 276, m + 330};
            String[] h = {"Descripción", "Cant.", "Precio", "ITBIS", "Importe"};
            for (int i = 0; i < h.length; i++) txt(g2, h[i], cx[i], ty + 13, Tipografia.semibold(7.5f), Color.WHITE);
            String[][] it = {{"Refresco Cola 20oz", "24", "75.00", "324.00", "1,800.00"}, {"Papitas 45g", "12", "35.00", "75.60", "420.00"}, {"Galletas soda", "10", "40.00", "72.00", "400.00"}};
            for (int r = 0; r < it.length; r++) {
                int y = ty + 38 + r * 22;
                for (int i = 0; i < 5; i++) txt(g2, it[r][i], cx[i], y, i == 4 ? Tipografia.semibold(8f) : Tipografia.regular(8f), Paleta.CARBON);
                g2.setColor(Paleta.LINEA); g2.draw(new Line2D.Double(m, y + 8, W - m, y + 8));
            }
            int tx = W - m - 170, yy = ty + 118;
            txt(g2, "Subtotal gravado", tx, yy, Tipografia.regular(8f), Paleta.TEXTO_SUAVE); der(g2, DatosDemo.rd(2620), W - m, yy, Tipografia.semibold(8f), Paleta.CARBON);
            txt(g2, "ITBIS 18 %", tx, yy + 15, Tipografia.regular(8f), Paleta.TEXTO_SUAVE); der(g2, DatosDemo.rd(471.60), W - m, yy + 15, Tipografia.semibold(8f), Paleta.CARBON);
            g2.setColor(Paleta.CARBON); g2.fill(new java.awt.geom.Rectangle2D.Double(tx, yy + 23, 170, 0.8));
            txt(g2, "TOTAL", tx, yy + 40, Tipografia.bold(10f), Paleta.CARBON); der(g2, DatosDemo.rd(3091.60), W - m, yy + 40, Tipografia.bold(11f), Paleta.CARBON);
            int qy = yy + 64;
            qr(g2, m, qy, 80);
            txt(g2, "Código de seguridad: 7Hk2Qp", m + 94, qy + 12, Tipografia.semibold(8f), Paleta.CARBON);
            txt(g2, "Firma digital: 25-11-2026 14:30:12", m + 94, qy + 26, Tipografia.regular(7.5f), Paleta.TEXTO_SUAVE);
            txt(g2, "Consulta en dgii.gov.do", m + 94, qy + 40, Tipografia.regular(7.5f), Paleta.AZUL_ACERO);
            g2.setColor(Paleta.LINEA); g2.fill(new java.awt.geom.Rectangle2D.Double(m, qy + 100, W - 2 * m, 1));
            txt(g2, "Representación impresa de un comprobante fiscal electrónico.", m, qy + 116, Tipografia.regular(7f), Paleta.TEXTO_TENUE);
            String gr = "Gracias por su compra · Kiosko";
            g2.setFont(Tipografia.semibold(7.5f)); g2.setColor(Paleta.TEXTO_SUAVE);
            g2.drawString(gr, (W - g2.getFontMetrics().stringWidth(gr)) / 2f, H - 26);
            g2.dispose();
        }

        private static void txt(Graphics2D g, String s, double x, double y, Font f, Color c) { g.setFont(f); g.setColor(c); g.drawString(s, (float) x, (float) y); }
        private static void der(Graphics2D g, String s, double x, double y, Font f, Color c) { g.setFont(f); g.setColor(c); g.drawString(s, (float) (x - g.getFontMetrics().stringWidth(s)), (float) y); }

        /** Código QR de ejemplo (patrón ilustrativo, no codifica datos). */
        private static void qr(Graphics2D g, int x, int y, int tam) {
            int n = 25; double c = tam / (double) n;
            Random r = new Random(7);
            g.setColor(Paleta.CARBON);
            for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
                boolean fin = (i < 8 && j < 8) || (i > 16 && j < 8) || (i < 8 && j > 16);
                if (!fin && r.nextDouble() > 0.52) g.fill(new java.awt.geom.Rectangle2D.Double(x + i * c, y + j * c, c + 0.2, c + 0.2));
            }
            int[][] f = {{0, 0}, {18, 0}, {0, 18}};
            for (int[] p : f) {
                g.setColor(Paleta.CARBON); g.fill(new java.awt.geom.Rectangle2D.Double(x + p[0] * c, y + p[1] * c, 7 * c, 7 * c));
                g.setColor(Color.WHITE); g.fill(new java.awt.geom.Rectangle2D.Double(x + (p[0] + 1) * c, y + (p[1] + 1) * c, 5 * c, 5 * c));
                g.setColor(Paleta.CARBON); g.fill(new java.awt.geom.Rectangle2D.Double(x + (p[0] + 2) * c, y + (p[1] + 2) * c, 3 * c, 3 * c));
            }
        }
    }
}
