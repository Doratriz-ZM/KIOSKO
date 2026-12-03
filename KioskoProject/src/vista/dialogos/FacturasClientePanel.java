package vista.dialogos;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import repository.AlmacenDatos.ClienteRegistro;
import repository.AlmacenDatos.ComprobanteRegistro;
import repository.AlmacenDatos.EstadoDGII;
import vista.componentes.*;
import vista.marco.Navegador;
import vista.tema.*;


public class FacturasClientePanel extends JPanel {

    private final List<ComprobanteRegistro> todos;
    private final JPanel zona = new JPanel(new BorderLayout());
    private List<ComprobanteRegistro> visibles = List.of();
    private final JLabel pieTexto = Ui.texto("", Tipografia.regular(13f), Paleta.TEXTO_SUAVE);
    private int periodo = 0, estado = 0;

    public FacturasClientePanel(ClienteRegistro r, List<ComprobanteRegistro> comprobantes) {
        super(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[][][][grow,fill][]"));
        this.todos = comprobantes;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(640, 800));

        JPanel cab = new JPanel(new MigLayout("insets 20 24 20 24, gap 0, fillx", "[]14[]12[grow][]", "[][]")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Color.WHITE); g.fillRect(0, 0, getWidth(), getHeight()); g.setColor(Paleta.LINEA); g.fillRect(0, getHeight() - 1, getWidth(), 1); }
        };
        Boton cerrar = Boton.icono("derecha", Boton.Tipo.SUAVE, 36, "Cerrar panel");
        cerrar.addActionListener(e -> Navegador.cerrar());
        cab.add(cerrar, "spany 2, aligny center");
        cab.add(Graficos.avatar(r.iniciales(), 44, Paleta.AZUL_ACERO), "spany 2");
        cab.add(Ui.texto(r.cliente().getNombre(), Tipografia.semibold(18f), Paleta.CARBON), "growx, wmin 0");
        Boton nueva = new Boton("Nueva factura", "mas", Boton.Tipo.PRIMARIO, 40);
        nueva.addActionListener(e -> Navegador.ir("Ventas"));
        cab.add(nueva, "spany 2, wrap");
        JPanel sub = Ui.transparente(new MigLayout("insets 0, gap 10"));
        sub.add(Ui.texto(r.tieneRnc() ? "RNC " + Formato.rnc(r.cliente().getRncCedula()) : "Sin RNC", Tipografia.regular(13f), Paleta.TEXTO_SUAVE));
        sub.add(Insignia.tipoEcf(r.tipoEcf()));
        cab.add(sub, "gaptop 4");
        add(cab);

        LocalDate ini = LocalDate.now().withDayOfMonth(1);
        List<ComprobanteRegistro> notas = comprobantes.stream().filter(ComprobanteRegistro::esNotaCredito).collect(Collectors.toList());
        String mes = ini.getMonth().getDisplayName(TextStyle.FULL, Formato.ES);
        JPanel kpis = Ui.transparente(new MigLayout("insets 20 24 0 24, gap 12, fillx", "[grow,fill][grow,fill][grow,fill]"));
        String[][] k = {{"Facturado en " + mes, Formato.rd(r.facturadoMes())},
                        {"Facturas emitidas", String.valueOf(comprobantes.stream().filter(ComprobanteRegistro::esFactura).count())},
                        {"Notas de crédito (" + notas.size() + ")", Formato.rd(-notas.stream().mapToDouble(ComprobanteRegistro::total).sum())}};
        for (String[] x : k) {
            Bloque b = new Bloque(new MigLayout("insets 12 14 12 14, gap 0, wrap 1"), Paleta.GRIS_CLARO, 10);
            b.add(Ui.ayuda(x[0])); b.add(Ui.texto(x[1], Tipografia.bold(17f), Paleta.CARBON), "gaptop 4");
            kpis.add(b);
        }
        add(kpis);

        JPanel filtros = Ui.transparente(new MigLayout("insets 20 24 16 24, gap 12, fillx", "[300!][grow,fill]"));
        Segmentado seg = new Segmentado(0, "Este mes", "3 meses", "Todo");
        seg.alCambiar(i -> { periodo = i; mostrar(); });
        filtros.add(seg, "h 44!, growx");
        Campo est = Campo.lista(null, "Todos los estados", "Aceptado", "Procesando", "Rechazado", "Condicional", "Anulado").icono("filtro");
        JComboBox<?> cb = (JComboBox<?>) est.control();
        cb.addActionListener(e -> { estado = cb.getSelectedIndex(); mostrar(); });
        filtros.add(est);
        add(filtros);

        zona.setBackground(Color.WHITE);
        zona.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Paleta.LINEA));
        add(zona, "grow");

        JPanel pie = new JPanel(new MigLayout("insets 16 24 16 24, gap 12, fillx", "[grow][]")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Color.WHITE); g.fillRect(0, 0, getWidth(), getHeight()); g.setColor(Paleta.LINEA); g.fillRect(0, 0, getWidth(), 1); }
        };
        pie.add(pieTexto);
        Boton estadoCuenta = new Boton("Estado de cuenta", "descargar", Boton.Tipo.CONTORNO_ACERO);
        estadoCuenta.addActionListener(e -> {
            java.nio.file.Path p = Impresion.elegirDestino("Estado de cuenta " + r.cliente().getNombre(), "pdf", "Estado de cuenta");
            if (p == null) return;
            List<util.PdfImagenes.Pagina> paginas = Impresion.reporte("Estado de cuenta",
                r.cliente().getNombre() + (r.tieneRnc() ? " · RNC " + Formato.rnc(r.cliente().getRncCedula()) : ""), visibles, false);
            Impresion.guardar("Estado de cuenta guardado", p, () -> Service.Servicios.exportacion.pdf(paginas, p));
        });
        pie.add(estadoCuenta);
        add(pie, "hmin pref");
        mostrar();
    }

    private void mostrar() {
        LocalDate hoy = LocalDate.now();
        LocalDate desde = periodo == 0 ? hoy.withDayOfMonth(1) : periodo == 1 ? hoy.minusMonths(3) : LocalDate.MIN;
        EstadoDGII[] est = {null, EstadoDGII.ACEPTADO, EstadoDGII.PROCESANDO, EstadoDGII.RECHAZADO, EstadoDGII.CONDICIONAL, EstadoDGII.ANULADO};
        List<ComprobanteRegistro> lista = todos.stream()
            .filter(c -> !c.fecha().isBefore(desde))
            .filter(c -> estado == 0 || c.estado() == est[estado])
            .collect(Collectors.toList());
        zona.removeAll();
        if (lista.isEmpty()) {
            zona.add(EstadoVacio.vacio("recibo", "Sin comprobantes", "Este cliente no tiene comprobantes en el período elegido."));
        } else {
            List<Tabla.Columna<ComprobanteRegistro>> cols = List.of(
                Tabla.<ComprobanteRegistro>col("e-NCF", 150, ComprobanteRegistro::numero).fuerte(),
                Tabla.<ComprobanteRegistro>col("Fecha", 110, c -> Formato.fecha(c.fecha())).color(Paleta.TEXTO_SUAVE).orden(ComprobanteRegistro::fecha),
                Tabla.<ComprobanteRegistro>colDer("Total", 140, c -> Formato.rd(c.totalConSigno())).fuerte().orden(ComprobanteRegistro::totalConSigno),
                Tabla.<ComprobanteRegistro>col("Estado DGII", 150, c -> Insignia.estado(c.estado())).orden(c -> c.estado().ordinal()),
                Tabla.<ComprobanteRegistro>col("", 40, c -> new JLabel(Iconos.de("derecha", 18, new Color(0x9AA8B6)))));
            Tabla<ComprobanteRegistro> t = new Tabla<>(cols, lista);
            t.setToolTipText("Doble clic para ver el comprobante");
            t.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    ComprobanteRegistro c = t.filaSeleccionada();
                    if (e.getClickCount() == 2 && c != null && c.encf() != null) new DocumentoDialogo(c, 1).abrir();
                }
            });
            JScrollPane sp = new JScrollPane(t);
            sp.setBorder(BorderFactory.createEmptyBorder());
            sp.getViewport().setBackground(Color.WHITE);
            zona.add(sp);
        }
        visibles = lista;
        pieTexto.setText("Mostrando " + lista.size() + " de " + todos.size() + " comprobantes");
        zona.revalidate(); zona.repaint();
    }

    @Override protected void paintBorder(Graphics g) {
        g.setColor(Paleta.LINEA); g.fillRect(0, 0, 1, getHeight());
    }
}
