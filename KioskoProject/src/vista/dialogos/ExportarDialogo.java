package vista.dialogos;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.componentes.*;
import java.util.List;
import repository.AlmacenDatos.ComprobanteRegistro;
import vista.marco.Navegador;
import vista.tema.*;


public class ExportarDialogo extends ModalBase {

    private int formato = 0;
    private final JCheckBox[] incluir = new JCheckBox[4];
    private List<ComprobanteRegistro> comprobantes;
    private final JLabel cantidad = Ui.texto("", Tipografia.semibold(14f), Paleta.CARBON);
    private final JLabel totalNeto = Ui.ayuda("");
    private Boton exportar;
    private final Interruptor conDetalle = new Interruptor(true);
    private String periodo;


    public List<ComprobanteRegistro> seleccionados() {
        return comprobantes.stream().filter(c ->
            c.esCierre() ? incluir[3].isSelected()
          : c.esNotaCredito() ? incluir[2].isSelected()
          : "31".equals(c.tipoEcf()) ? incluir[0].isSelected()
          : incluir[1].isSelected()).collect(java.util.stream.Collectors.toList());
    }

    private void actualizar() {
        List<ComprobanteRegistro> l = seleccionados();
        double total = l.stream().filter(c -> !c.esCierre()).mapToDouble(ComprobanteRegistro::totalConSigno).sum();
        cantidad.setText(l.size() + (l.size() == 1 ? " comprobante" : " comprobantes"));
        totalNeto.setText("Total neto " + Formato.rd(total));
        if (exportar != null) exportar.setEnabled(!l.isEmpty());
    }
    private final Opcion[] ops = new Opcion[4];

    public ExportarDialogo(List<ComprobanteRegistro> comprobantes, String periodo) {
        super("Exportar comprobantes", "Período: " + periodo + ". Elige el formato y qué incluir.", 720);
        this.periodo = periodo;
        cuerpo.add(seccion("Formato"), "wrap, gapbottom 8");
        JPanel g = Ui.transparente(new MigLayout("insets 0, gap 12, wrap 2, fillx", "[grow,fill][grow,fill]"));
        String[][] f = {{"hoja", "Excel (.xlsx)", "Tabla con totales por tipo"}, {"archivo", "CSV", "Para otros sistemas"}, {"imprimir", "PDF", "Reporte listo para imprimir"}, {"archivar", "XML (.zip)", "Un XML por e-CF (sin firma digital)"}};
        for (int i = 0; i < 4; i++) {
            Opcion o = new Opcion(f[i][0], f[i][1], f[i][2], i == 0);
            ops[i] = o; final int k = i;
            Ui.alClic(o, () -> { formato = k; for (Opcion x : ops) x.sel = x == ops[k]; g.repaint(); });
            g.add(o, "h 66!");
        }
        cuerpo.add(g, "growx, wrap, gapbottom 18");
        cuerpo.add(seccion("Incluir"), "wrap, gapbottom 8");
        JPanel inc = Ui.transparente(new MigLayout("insets 0, gap 12 28"));
        String[][] ii = {{"Facturas 31", "1"}, {"Facturas 32", "1"}, {"Notas de crédito 34", "1"}, {"Cierres diarios", "0"}};
        for (int i = 0; i < ii.length; i++) {
            JCheckBox c = new JCheckBox(ii[i][0], ii[i][1].equals("1")); c.setFont(Tipografia.semibold(14f)); c.setOpaque(false);
            incluir[i] = c;
            c.addActionListener(e -> actualizar());
            inc.add(c);
        }
        cuerpo.add(inc, "wrap, gapbottom 16");
        Bloque det = new Bloque(new MigLayout("insets 12 16 12 16, gap 0, fillx", "[grow][]", "[][]"), Paleta.GRIS_CLARO, 10);
        det.add(Ui.texto("Incluir detalle de productos", Tipografia.semibold(14f), Paleta.CARBON));
        det.add(conDetalle, "spany 2, wrap");
        det.add(Ui.ayuda("Agrega una fila por cada artículo facturado"));
        cuerpo.add(det, "growx");

        this.comprobantes = comprobantes;
        JPanel r = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        r.add(cantidad);
        r.add(totalNeto);
        pieIzq.add(r);
        botonCancelar();
        exportar = botonPrincipal("Exportar", "descargar", this::exportar);
        actualizar();
    }

    private void exportar() {
        List<ComprobanteRegistro> l = seleccionados();
        if (l.isEmpty()) { Navegador.aviso("No hay comprobantes para exportar", "Marca al menos un tipo en «Incluir».", Navegador.TipoAviso.ERROR); return; }
        boolean detalle = conDetalle.activo();
        String nombre = "Comprobantes " + periodo + " " + java.time.LocalDate.now();
        String[] ext = {"xlsx", "csv", "pdf", "zip"};
        String[] desc = {"Libro de Excel", "Archivo CSV", "Reporte PDF", "XML de los e-CF"};
        java.nio.file.Path p = Impresion.elegirDestino(nombre, ext[formato], desc[formato]);
        if (p == null) return;
        Navegador.cerrar();
        Service.ExportacionService ex = Service.Servicios.exportacion;
        String ok = l.size() + (l.size() == 1 ? " comprobante exportado" : " comprobantes exportados");
        switch (formato) {
            case 0 -> Impresion.guardar(ok, p, () -> ex.excel(l, detalle, p));
            case 1 -> Impresion.guardar(ok, p, () -> ex.csv(l, detalle, p));
            case 2 -> {
                List<util.PdfImagenes.Pagina> paginas = Impresion.reporte("Comprobantes fiscales", "Período: " + periodo, l, detalle);
                Impresion.guardar(ok, p, () -> ex.pdf(paginas, p));
            }
            default -> Impresion.guardar(ok, p, () -> ex.xmlZip(l, p));
        }
    }

    static final class Opcion extends JPanel {
        boolean sel;
        Opcion(String icono, String t, String s, boolean sel) {
            super(new MigLayout("insets 12 14 12 14, gap 0", "[]12[grow][]", "[][]"));
            this.sel = sel; setOpaque(false); setCursor(Ui.mano());
            add(new JComponent() {
                { setPreferredSize(new Dimension(38, 38)); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Ui.aa(g);
                    boolean s = Opcion.this.sel;
                    Ui.rellenarRedondeado(g2, s ? Paleta.VERDE_SUAVE : Paleta.GRIS_CLARO, 0, 0, 38, 38, 8);
                    Iconos.pintar(g2, icono, 9, 9, 20, s ? Paleta.VERDE : Paleta.AZUL_PETROLEO);
                    g2.dispose();
                }
            }, "spany 2");
            add(Ui.texto(t, Tipografia.semibold(14f), Paleta.CARBON));
            add(new JComponent() {
                { setPreferredSize(new Dimension(20, 20)); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Ui.aa(g);
                    boolean s = Opcion.this.sel;
                    g2.setColor(Color.WHITE); g2.fillOval(0, 0, 19, 19);
                    g2.setColor(s ? Paleta.VERDE : new Color(0xB8C3CE)); g2.setStroke(new BasicStroke(1.5f)); g2.drawOval(1, 1, 17, 17);
                    if (s) g2.fillOval(5, 5, 10, 10);
                    g2.dispose();
                }
            }, "spany 2, wrap");
            add(Ui.ayuda(s));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            Ui.rellenarRedondeado(g2, sel ? new Color(0xF3F8F5) : Color.WHITE, 0, 0, getWidth(), getHeight(), 10);
            Ui.bordeRedondeado(g2, sel ? Paleta.VERDE : Paleta.LINEA, 0, 0, getWidth(), getHeight(), 10, sel ? 2f : 1f);
            g2.dispose();
        }
    }
}
