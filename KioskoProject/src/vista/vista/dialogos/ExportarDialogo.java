package vista.dialogos;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import kiosko.vista.componentes.*;
import kiosko.vista.datos.DatosDemo;
import kiosko.vista.marco.Navegador;
import kiosko.vista.tema.*;

public class ExportarDialogo extends ModalBase {

    private int formato = 0;
    private final Opcion[] ops = new Opcion[4];

    public ExportarDialogo() {
        super("Exportar comprobantes", "Elige el formato y el período. Se respetan los filtros activos.", 720);
        cuerpo.add(seccion("Formato"), "wrap, gapbottom 8");
        JPanel g = Ui.transparente(new MigLayout("insets 0, gap 12, wrap 2, fillx", "[grow,fill][grow,fill]"));
        String[][] f = {{"hoja", "Excel (.xlsx)", "Tabla con totales por tipo"}, {"archivo", "CSV", "Para otros sistemas"}, {"imprimir", "PDF", "Reporte listo para imprimir"}, {"archivar", "XML (.zip)", "e-CF firmados, uno por archivo"}};
        for (int i = 0; i < 4; i++) {
            Opcion o = new Opcion(f[i][0], f[i][1], f[i][2], i == 0);
            ops[i] = o; final int k = i;
            Ui.alClic(o, () -> { formato = k; for (Opcion x : ops) x.sel = x == ops[k]; g.repaint(); });
            g.add(o, "h 66!");
        }
        cuerpo.add(g, "growx, wrap, gapbottom 18");
        cuerpo.add(seccion("Período"), "wrap, gapbottom 8");
        cuerpo.add(new Segmentado(3, "Hoy", "Esta semana", "Este mes", "Personalizado"), "growx, h 44!, wrap, gapbottom 12");
        JPanel fechas = Ui.transparente(new MigLayout("insets 0, gap 16, fillx", "[grow,fill][grow,fill]"));
        fechas.add(Campo.texto("Desde", "01/11/2026", "dd/mm/aaaa").icono("calendario"));
        fechas.add(Campo.texto("Hasta", "25/11/2026", "dd/mm/aaaa").icono("calendario"));
        cuerpo.add(fechas, "growx, wrap, gapbottom 18");
        cuerpo.add(seccion("Incluir"), "wrap, gapbottom 8");
        JPanel inc = Ui.transparente(new MigLayout("insets 0, gap 28"));
        String[][] ii = {{"Facturas 31", "1"}, {"Facturas 32", "1"}, {"Notas de crédito 34", "1"}, {"Cierres diarios", "0"}};
        for (String[] x : ii) { JCheckBox c = new JCheckBox(x[0], x[1].equals("1")); c.setFont(Tipografia.semibold(14f)); c.setOpaque(false); inc.add(c); }
        cuerpo.add(inc, "wrap, gapbottom 16");
        Bloque det = new Bloque(new MigLayout("insets 12 16 12 16, gap 0, fillx", "[grow][]", "[][]"), Paleta.GRIS_CLARO, 10);
        det.add(Ui.texto("Incluir detalle de productos", Tipografia.semibold(14f), Paleta.CARBON));
        det.add(new Interruptor(true), "spany 2, wrap");
        det.add(Ui.ayuda("Agrega una fila por cada artículo facturado"));
        cuerpo.add(det, "growx");

        JPanel r = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        r.add(Ui.texto("412 comprobantes", Tipografia.semibold(14f), Paleta.CARBON));
        r.add(Ui.ayuda("Total " + DatosDemo.rd(186540.20) + " · aprox. 180 KB"));
        pieIzq.add(r);
        botonCancelar();
        botonPrincipal("Exportar", "descargar", () -> {
            Navegador.cerrar();
            String[] n = {"comprobantes_nov-2026.xlsx", "comprobantes_nov-2026.csv", "reporte_comprobantes_nov-2026.pdf", "e-CF_nov-2026.zip"};
            Navegador.aviso("Exportación lista", n[formato] + " · guardado en Descargas", Navegador.TipoAviso.EXITO);
        });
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
