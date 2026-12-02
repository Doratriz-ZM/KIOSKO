package vista.paginas;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import model.DetalleVenta;
import model.Producto;
import repository.AlmacenDatos;
import repository.AlmacenDatos.ClienteRegistro;
import vista.componentes.*;
import vista.dialogos.ConfirmarFacturaDialogo;
import vista.dialogos.Dialogos;
import vista.marco.Navegador;
import vista.tema.*;


public class VentasPagina extends Pagina {


    private final Map<String, Integer> carrito = new LinkedHashMap<>();
    private final Map<String, Producto> productos = new LinkedHashMap<>();
    private final Set<String> masVendidos = new HashSet<>();
    private final Map<String, Tile> tiles = new LinkedHashMap<>();
    private ClienteRegistro cliente;  
    private String filtroCategoria = "Todos", filtroTexto = "";

    private JPanel lineas, grid;
    private JLabel subtotal, itbis, total, conteo, lblCliente, lblTipo;

    public VentasPagina() {
        super("[grow,fill]16:24[320:34%:400,fill]", "[grow,fill]");
        instalarAtajos();
    }

    @Override protected String titulo() { return "Ventas"; }

    @Override protected void construir() throws SQLException {
        productos.clear(); tiles.clear(); masVendidos.clear();
        for (Producto p : datos.listarProductos()) productos.put(p.getCodigo(), p);
        LocalDate hoy = LocalDate.now();
        datos.masVendidos(hoy.minusDays(29), hoy.plusDays(1), 8).forEach(v -> masVendidos.add(v.producto().getCodigo()));
        carrito.keySet().removeIf(k -> !productos.containsKey(k));

        lineas = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        subtotal = valor(); itbis = valor();
        total = Ui.texto("", Tipografia.bold(22f), Paleta.CARBON);
        conteo = Ui.texto("", Tipografia.regular(13f), Paleta.TEXTO_SUAVE);
        lblCliente = Ui.texto("", Tipografia.semibold(14f), Paleta.CARBON);
        lblTipo = Ui.texto("", Tipografia.regular(12f), Paleta.TEXTO_SUAVE);
        mostrarCliente();

        add(catalogo());
        add(panelCarrito());
        refrescar();
    }

    private static JLabel valor() { return Ui.texto("", Tipografia.semibold(14f), Paleta.CARBON); }



    private JComponent catalogo() {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[][]16[]16[grow,fill]"));
        p.add(Ui.titulo("Ventas"), "gapbottom 14");
        Campo buscar = buscador("Buscar producto o escanear código…", filtroTexto, t -> { filtroTexto = t; filtrar(); });
        buscar.oscuro();
        buscar.campoTexto().setCaretColor(Color.WHITE);
        buscar.campoTexto().addActionListener(e -> {      
            Producto pr = productos.get(buscar.campoTexto().getText().trim());
            if (pr != null) { agregar(pr); buscar.campoTexto().setText(""); }
        });
        Boton escanear = Boton.icono("escanear", Boton.Tipo.SECUNDARIO, 44, "Escanear código de barras");
        escanear.addActionListener(e -> buscar.campoTexto().requestFocusInWindow());
        buscar.conBoton(escanear);
        p.add(buscar);

        JPanel chips = Ui.transparente(new MigLayout("insets 0, gap 8"));
        ButtonGroup bg = new ButtonGroup();
        for (String cat : new String[]{"Todos", "Gravados", "Exentos", "Stock bajo"}) {
            Chip c = new Chip(cat); c.setSelected(cat.equals(filtroCategoria));
            c.addActionListener(e -> { filtroCategoria = cat; filtrar(); });
            bg.add(c); chips.add(c);
        }
        Chip top = new Chip("Más vendidos").destacado(); top.setSelected(filtroCategoria.equals("Más vendidos"));
        top.addActionListener(e -> { filtroCategoria = "Más vendidos"; filtrar(); });
        bg.add(top); chips.add(top);
        p.add(chips, "wmin 0");

        if (productos.isEmpty()) {
            p.add(vacio("paquete", "No hay productos registrados", "Agrega productos en la sección Productos para venderlos aquí."), "grow");
            return p;
        }
        grid = new JPanel(new GridAdaptable(160, 172, 12)) {
            @Override public Dimension getPreferredSize() { return ((GridAdaptable) getLayout()).preferredLayoutSize(this); }
        };
        grid.setOpaque(false);
        for (Producto pr : productos.values()) { Tile t = new Tile(pr); tiles.put(pr.getCodigo(), t); grid.add(t); }
        p.add(desplazable(grid), "grow");
        filtrar();
        return p;
    }

    private void filtrar() {
        if (grid == null) return;
        tiles.forEach((cod, t) -> {
            Producto pr = t.p;
            boolean cat;
            switch (filtroCategoria) {
                case "Gravados": cat = pr.getItbis() > 0; break;
                case "Exentos": cat = pr.getItbis() == 0; break;
                case "Stock bajo": cat = AlmacenDatos.stockBajo(pr); break;
                case "Más vendidos": cat = masVendidos.contains(cod); break;
                default: cat = true;
            }
            boolean txt = filtroTexto.isEmpty() || pr.getNombre().toLowerCase().contains(filtroTexto) || cod.toLowerCase().contains(filtroTexto);
            t.setVisible(cat && txt);
        });
        grid.revalidate(); grid.repaint();
    }

   

    static final class GridAdaptable implements LayoutManager {
        final int w, h, gap;
        GridAdaptable(int w, int h, int gap) { this.w = w; this.h = h; this.gap = gap; }
        public void addLayoutComponent(String n, Component c) {}
        public void removeLayoutComponent(Component c) {}
        public Dimension minimumLayoutSize(Container p) { return new Dimension(w, h); }
        public Dimension preferredLayoutSize(Container p) {
            int ancho = p.getParent() != null ? p.getParent().getWidth() : 4 * (w + gap);
            int cols = Math.max(1, (ancho + gap) / (w + gap));
            int n = 0; for (Component c : p.getComponents()) if (c.isVisible()) n++;
            int filas = (n + cols - 1) / cols;
            return new Dimension(ancho, filas * (h + gap));
        }
        public void layoutContainer(Container p) {
            int cols = Math.max(1, (p.getWidth() + gap) / (w + gap));
            double cw = (p.getWidth() - (cols - 1) * gap) / (double) cols;
            int i = 0;
            for (Component c : p.getComponents()) {
                if (!c.isVisible()) continue;
                int col = i % cols, fila = i / cols;
                c.setBounds((int) Math.round(col * (cw + gap)), fila * (h + gap), (int) Math.floor(cw), h);
                i++;
            }
        }
    }


    private final class Tile extends JPanel {
        final Producto p; boolean hover;
        private final JLabel nombre, precio; private final JComponent foto;
        @Override public void doLayout() {
            int w = getWidth() - 24;
            foto.setBounds(12, 12, w, 80);
            nombre.setBounds(12, 100, w - 4, 38);
            precio.setBounds(12, getHeight() - 34, w, 20);
        }
        Tile(Producto p) {
            super(null);
            this.p = p;
            setOpaque(false);
            boolean agotado = p.getStockDisponible() <= 0;
            setCursor(agotado ? Cursor.getDefaultCursor() : Ui.mano());
            setToolTipText(p.getNombre() + " · " + Formato.rd(p.getPrecioVenta()) + " · stock " + p.getStockDisponible());
            JLayeredPane capa = new JLayeredPane() { @Override public void doLayout() { for (Component c : getComponents()) if ("foto".equals(c.getName())) c.setBounds(0, 0, getWidth(), getHeight()); } };
            capa.setPreferredSize(new Dimension(40, 80)); capa.setMinimumSize(new Dimension(40, 80));
            JComponent img = Graficos.fotoProducto(p, 136, 80, 8); img.setName("foto");
            capa.add(img, JLayeredPane.DEFAULT_LAYER);
            if (p.getItbis() == 0) { Insignia e = Insignia.exento(); e.setBounds(6, 6, e.getPreferredSize().width, e.getPreferredSize().height); capa.add(e, JLayeredPane.PALETTE_LAYER); }
            if (agotado || AlmacenDatos.stockBajo(p)) {
                Insignia s = agotado ? new Insignia("Agotado", null, Paleta.ERR_FONDO, null, Paleta.ERR_TEXTO, Tipografia.semibold(10f), 6, 2, 5) : Insignia.stockBajo(p.getStockDisponible());
                capa.add(s, JLayeredPane.PALETTE_LAYER);
                capa.addComponentListener(new ComponentAdapter() { @Override public void componentResized(ComponentEvent e) { Dimension d = s.getPreferredSize(); s.setBounds(capa.getWidth() - d.width - 6, 6, d.width, d.height); } });
            }
            foto = capa;
            nombre = Ui.parrafo(p.getNombre(), Tipografia.semibold(13f), agotado ? Paleta.TEXTO_TENUE : Paleta.CARBON, 132);
            nombre.setVerticalAlignment(SwingConstants.TOP);
            precio = Ui.texto(Formato.rd(p.getPrecioVenta()), Tipografia.semibold(15f), agotado ? Paleta.TEXTO_TENUE : Paleta.CARBON);
            add(foto); add(nombre); add(precio);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { agregar(p); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            Integer q = carrito.get(p.getCodigo());
            Ui.sombra(g2, 2, 2, getWidth() - 4, getHeight() - 4, 12, hover ? 5 : 2, hover ? 0.14f : 0.08f, hover ? 3 : 1);
            Ui.rellenarRedondeado(g2, Color.WHITE, 2, 2, getWidth() - 4, getHeight() - 4, 12);
            Ui.bordeRedondeado(g2, q != null ? Paleta.VERDE : Paleta.LINEA, 2, 2, getWidth() - 4, getHeight() - 4, 12, q != null ? 2f : 1f);
            if (q != null) {
                g2.setColor(Paleta.VERDE); g2.fillOval(getWidth() - 36, getHeight() - 36, 24, 24);
                g2.setColor(Color.WHITE); g2.setFont(Tipografia.bold(12f));
                FontMetrics fm = g2.getFontMetrics(); String s = String.valueOf(q);
                g2.drawString(s, getWidth() - 24 - fm.stringWidth(s) / 2f, getHeight() - 24 - fm.getHeight() / 2f + fm.getAscent());
            }
            g2.dispose();
        }
    }



    private JComponent panelCarrito() {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[]10[grow,fill]14[]8[]"));
        JPanel estados = Ui.transparente(new MigLayout("insets 0, gap 8"));
        estados.add(Insignia.solida("FACTURA VÁLIDA", "ok", Paleta.VERDE));
        estados.add(Insignia.solida("PROCESANDO e-CF", "reloj", Paleta.AZUL_ACERO));
        p.add(estados);

        Tarjeta t = new Tarjeta(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[][][grow,fill][][]"), 12, 3, 0.10f, 1).recortar();
        JPanel cab = Ui.transparente(new MigLayout("insets 16 20 12 16, gap 10, fillx", "[][][grow][]"));
        cab.add(new JLabel(Iconos.de("carrito", 24, Paleta.AZUL_MARINO)));
        cab.add(Ui.texto("Carrito", Tipografia.semibold(20f), Paleta.CARBON));
        cab.add(conteo);
        Boton vaciar = Boton.icono("papelera", Boton.Tipo.SUAVE_VERDE, 36, "Vaciar carrito");
        vaciar.addActionListener(e -> { if (!carrito.isEmpty()) Dialogos.confirmar("¿Vaciar el carrito?", "Se quitarán todos los productos de esta venta.", "Vaciar", true, () -> { carrito.clear(); refrescar(); }); });
        cab.add(vaciar);
        t.add(cab);

        Bloque cli = new Bloque(new MigLayout("insets 10 12 10 12, gap 0", "[]12[grow][]", "[][]"), Paleta.GRIS_CLARO, 8);
        cli.add(new JLabel(Iconos.de("usuario", 22, Paleta.AZUL_ACERO)), "spany 2");
        cli.add(lblCliente);
        JLabel cambiar = Ui.enlace("Cambiar");
        Ui.alClic(cambiar, this::elegirCliente);
        cli.add(cambiar, "spany 2, wrap");
        cli.add(lblTipo);
        JPanel envCli = Ui.transparente(new MigLayout("insets 0 16 8 16, fill")); envCli.add(cli, "grow");
        t.add(envCli);

        t.add(desplazable(lineas), "grow");

        JPanel ecf = Ui.transparente(new MigLayout("insets 8 20 10 20, gap 6"));
        ecf.add(new JLabel(Iconos.de("ok", 16, Paleta.AZUL_ACERO)));
        ecf.add(Ui.texto("e-CF validado", Tipografia.semibold(13f), Paleta.AZUL_ACERO));
        t.add(ecf);

        JPanel tot = new JPanel(new MigLayout("insets 12 20 14 20, gap 6, wrap 2, fillx", "[grow][]"));
        tot.setBackground(Paleta.GRIS_CLARO);
        tot.add(Ui.texto("SUBTOTAL", Tipografia.semibold(13f), Paleta.TEXTO_SUAVE)); tot.add(subtotal, "alignx right");
        tot.add(Ui.texto("ITBIS", Tipografia.semibold(13f), Paleta.TEXTO_SUAVE)); tot.add(itbis, "alignx right");
        tot.add(Ui.separador(), "span 2, growx, gaptop 4, gapbottom 2");
        tot.add(Ui.texto("TOTAL", Tipografia.bold(16f), Paleta.CARBON)); tot.add(total, "alignx right");
        t.add(tot);
        p.add(t);

        JPanel botones = Ui.transparente(new MigLayout("insets 0, gap 12, fillx", "[grow,fill][grow,fill]"));
        Boton facturar = new Boton("FACTURAR", "recibo", Boton.Tipo.PRIMARIO, 56);
        facturar.addActionListener(e -> facturar());
        Boton anular = new Boton("ANULAR", "cerrar", Boton.Tipo.SECUNDARIO, 56);
        anular.addActionListener(e -> anular());
        botones.add(facturar, "h 56!"); botones.add(anular, "h 56!");
        p.add(botones);
        p.add(Ui.texto("F3 Facturar · F4 Cambiar cliente · F1 Atajos", Tipografia.regular(12f), Paleta.TEXTO_SUAVE), "alignx center");
        return p;
    }

    private void mostrarCliente() {
        if (cliente == null) { lblCliente.setText("Consumidor final"); lblTipo.setText("e-CF 32 · Factura de consumo"); }
        else {
            lblCliente.setText(cliente.cliente().getNombre());
            lblTipo.setText("31".equals(cliente.tipoEcf()) ? "e-CF 31 · Crédito fiscal" : "e-CF 32 · Factura de consumo");
        }
    }

    private void elegirCliente() {
        Dialogos.seleccionarCliente(c -> { cliente = c; mostrarCliente(); });
    }

    private void agregar(Producto p) {
        int q = carrito.getOrDefault(p.getCodigo(), 0);
        if (!p.tieneStock(q + 1)) {
            Navegador.aviso("Sin stock suficiente", p.getNombre() + ": quedan " + p.getStockDisponible() + " unidades.", Navegador.TipoAviso.ERROR);
            return;
        }
        carrito.put(p.getCodigo(), q + 1);
        refrescar();
    }

    private void facturar() {
        if (carrito.isEmpty()) { Navegador.aviso("El carrito está vacío", "Agrega al menos un producto para facturar.", Navegador.TipoAviso.ERROR); return; }
        double[] t = totales();
        List<DetalleVenta> lineas = new ArrayList<>();
        for (Map.Entry<String, Integer> e : carrito.entrySet()) lineas.add(new DetalleVenta(productos.get(e.getKey()), e.getValue()));
        new ConfirmarFacturaDialogo(cliente, lineas, t[0], t[1], () -> { carrito.clear(); Navegador.recargar(); }).abrir();
    }

    private void anular() {
        if (carrito.isEmpty()) return;
        Dialogos.confirmar("¿Anular esta venta?", "Se descartará el carrito actual. Esta acción no emite ningún comprobante.", "Anular venta", true, () -> {
            carrito.clear(); refrescar();
            Navegador.aviso("Venta anulada", null, Navegador.TipoAviso.INFO);
        });
    }

    private int unidades() { return carrito.values().stream().mapToInt(Integer::intValue).sum(); }


    private double[] totales() {
        double s = 0, i = 0;
        for (Map.Entry<String, Integer> e : carrito.entrySet()) {
            Producto p = productos.get(e.getKey());
            s += p.getPrecioVenta() * e.getValue();
            i += p.calcularITBIS() * e.getValue();
        }
        return new double[]{s, Math.round(i * 100) / 100.0};
    }

    private void refrescar() {
        if (lineas == null) return;
        lineas.removeAll();
        if (carrito.isEmpty()) lineas.add(EstadoVacio.vacio("carrito", "El carrito está vacío", "Toca un producto o escanea su código."), "growx");
        for (Map.Entry<String, Integer> e : carrito.entrySet()) lineas.add(linea(productos.get(e.getKey()), e.getValue()));
        double[] t = totales();
        subtotal.setText(Formato.rd(t[0]));
        itbis.setText(Formato.rd(t[1]));
        total.setText(Formato.rd(t[0] + t[1]));
        int u = unidades();
        conteo.setText(u == 1 ? "1 artículo" : u + " artículos");
        lineas.revalidate(); lineas.repaint();
        tiles.values().forEach(Component::repaint);
    }

    private JComponent linea(Producto p, int q) {
        JPanel f = new JPanel(new MigLayout("insets 8 16 8 12, gap 0", "[48!]12[grow]8[]8[]", "[][]")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Paleta.LINEA); g.fillRect(16, getHeight() - 1, getWidth() - 28, 1); }
        };
        f.setOpaque(false);
        f.add(Graficos.fotoProducto(p, 48, 48, 8), "spany 2, h 48!");
        f.add(Ui.texto(p.getNombre(), Tipografia.semibold(14f), Paleta.CARBON), "growx, wmin 0");
        f.add(Ui.texto(Formato.rd(p.getPrecioVenta() * q), Tipografia.semibold(14f), Paleta.CARBON), "alignx right");
        JButton borrar = new JButton(Iconos.de("papelera", 18, Paleta.VERDE));
        borrar.putClientProperty("JButton.buttonType", "toolBarButton");
        borrar.setToolTipText("Quitar " + p.getNombre());
        borrar.addActionListener(e -> { carrito.remove(p.getCodigo()); refrescar(); });
        f.add(borrar, "spany 2, aligny center, wrap");
        f.add(paso(p, q), "gaptop 4");
        f.add(Ui.texto(p.getItbis() == 0 ? "Exento" : "ITBIS " + Formato.entero(Math.round(p.getItbis())) + "%", Tipografia.regular(12f), Paleta.TEXTO_SUAVE), "alignx right, gaptop 4");
        return f;
    }


    private JComponent paso(Producto p, int q) {
        Bloque b = new Bloque(new MigLayout("insets 2 4 2 4, gap 0", "[]8[28!]8[]"), Color.WHITE, 6).borde(Paleta.LINEA);
        JButton menos = new JButton(Iconos.de("menos", 16, Paleta.TEXTO_SUAVE));
        JButton mas = new JButton(Iconos.de("mas", 16, Paleta.AZUL_ACERO));
        for (JButton x : new JButton[]{menos, mas}) { x.putClientProperty("JButton.buttonType", "toolBarButton"); x.setMargin(new Insets(2, 2, 2, 2)); }
        menos.setToolTipText("Restar uno"); mas.setToolTipText("Sumar uno");
        menos.addActionListener(e -> { if (q <= 1) carrito.remove(p.getCodigo()); else carrito.put(p.getCodigo(), q - 1); refrescar(); });
        mas.addActionListener(e -> agregar(p));
        JLabel n = Ui.texto(String.valueOf(q), Tipografia.semibold(13f), Paleta.CARBON);
        n.setHorizontalAlignment(SwingConstants.CENTER);
        b.add(menos); b.add(n, "growx"); b.add(mas);
        return b;
    }

    private void instalarAtajos() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW); ActionMap am = getActionMap();
        im.put(KeyStroke.getKeyStroke("F3"), "facturar"); am.put("facturar", new AbstractAction() { public void actionPerformed(ActionEvent e) { if (isShowing()) facturar(); } });
        im.put(KeyStroke.getKeyStroke("F4"), "cliente"); am.put("cliente", new AbstractAction() { public void actionPerformed(ActionEvent e) { if (isShowing()) elegirCliente(); } });
    }
}
